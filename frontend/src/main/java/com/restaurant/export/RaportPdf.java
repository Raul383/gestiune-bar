package com.restaurant.export;

import com.restaurant.model.rapoarte.DateRaport;
import com.restaurant.model.rapoarte.LinieRaport;
import com.restaurant.model.rapoarte.TipRaport;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RaportPdf {

    private static final float MARGINE = 40;
    private static final float MARIME_TEXT = 10;
    private static final float PAS_LINIE = 14;
    private static final float LATIME_TABEL = PDRectangle.A4.getWidth() - 2 * MARGINE;
    private static final float[] LATIMI_COLOANE = {295, 95, LATIME_TABEL - 390};

    public void salveaza(DateRaport raport, Path fisier) throws IOException {
        try (PDDocument document = new PDDocument();
             InputStream sursaFont = PDType0Font.class.getResourceAsStream(
                     "/org/apache/pdfbox/resources/ttf/LiberationSans-Regular.ttf")) {
            if (sursaFont == null) {
                throw new IOException("Fontul pentru exportul PDF nu a fost gasit.");
            }
            PDType0Font font = PDType0Font.load(document, sursaFont);
            document.getDocumentInformation().setTitle(raport.getTip().toString());
            document.getDocumentInformation().setAuthor("LOCAL");

            int index = 0;
            int numarPagina = 1;
            boolean totalScris = !raport.getTip().areValoare();
            do {
                PDPage pagina = new PDPage(PDRectangle.A4);
                document.addPage(pagina);
                try (PDPageContentStream continut = new PDPageContentStream(document, pagina)) {
                    float y = scrieAntet(continut, font, raport);
                    String[] coloane = getColoane(raport.getTip());
                    scrieRand(continut, font, coloane, List.of(coloane[0]), y, 28, true, raport.getTip());
                    y -= 28;

                    if (raport.getLinii().isEmpty()) {
                        scrieText(continut, font, "Nu sunt date pentru perioada selectată.",
                                MARGINE + 8, y - 22, MARIME_TEXT);
                        y -= 40;
                    }
                    while (index < raport.getLinii().size()) {
                        LinieRaport linie = raport.getLinii().get(index);
                        List<String> denumire = imparteText(font, linie.getDenumire(), LATIMI_COLOANE[0] - 16);
                        float inaltime = denumire.size() * PAS_LINIE + 12;
                        float spatiuNecesar = inaltime;
                        if (!totalScris && index == raport.getLinii().size() - 1) {
                            spatiuNecesar += 28;
                        }
                        if (y - spatiuNecesar < 50) {
                            break;
                        }

                        String ultimaColoana = linie.getUnitateMasura();
                        if (raport.getTip().areValoare()) {
                            ultimaColoana = formateazaNumar(linie.getValoare());
                        }
                        String[] valori = {linie.getDenumire(), formateazaNumar(linie.getCantitate()), ultimaColoana};
                        scrieRand(continut, font, valori, denumire, y, inaltime, false, raport.getTip());
                        y -= inaltime;
                        index++;
                    }
                    if (index == raport.getLinii().size() && !totalScris && y - 28 >= 50) {
                        String bonuri = "";
                        if (raport.getTip() == TipRaport.VANZARI) {
                            BigDecimal numarBonuri = BigDecimal.ZERO;
                            for (LinieRaport linie : raport.getLinii()) {
                                numarBonuri = numarBonuri.add(linie.getCantitate());
                            }
                            bonuri = formateazaNumar(numarBonuri);
                        }
                        String[] total = {"TOTAL", bonuri, formateazaNumar(raport.getTotalValoare())};
                        scrieRand(continut, font, total, List.of("TOTAL"), y, 28, true, raport.getTip());
                        totalScris = true;
                    }
                    scrieText(continut, font, "Pagina " + numarPagina, MARGINE, 25, 9);
                }
                numarPagina++;
            } while (index < raport.getLinii().size() || !totalScris);

            document.save(fisier.toFile());
        }
    }

    private float scrieAntet(PDPageContentStream continut, PDType0Font font,
                            DateRaport raport) throws IOException {
        DateTimeFormatter formatData = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        float y = PDRectangle.A4.getHeight() - MARGINE;
        scrieText(continut, font, "LOCAL", MARGINE, y, 20);
        scrieText(continut, font, raport.getTip().toString(), MARGINE, y - 28, 16);
        String perioada = "Perioada: " + raport.getDataDeLa().format(formatData)
                + " – " + raport.getDataPanaLa().format(formatData);
        scrieText(continut, font, perioada, MARGINE, y - 48, 11);

        return y - 67;
    }

    private String[] getColoane(TipRaport tip) {
        if (tip == TipRaport.VANZARI) {
            return new String[]{"Ziua", "Bonuri", "Valoare (lei)"};
        }
        if (tip == TipRaport.PRODUSE) {
            return new String[]{"Produs", "Cantitate", "Valoare (lei)"};
        }
        return new String[]{"Produs", "Cantitate", "U.M."};
    }

    private void scrieRand(PDPageContentStream continut, PDType0Font font, String[] valori,
                          List<String> denumire, float y, float inaltime,
                          boolean antet, TipRaport tip) throws IOException {
        if (antet) {
            continut.setNonStrokingColor(0.94f);
            continut.addRect(MARGINE, y - inaltime, LATIME_TABEL, inaltime);
            continut.fill();
            continut.setNonStrokingColor(0f);
        }
        continut.setStrokingColor(0.75f);
        continut.setLineWidth(0.5f);
        continut.addRect(MARGINE, y - inaltime, LATIME_TABEL, inaltime);
        float x = MARGINE;
        for (int i = 0; i < LATIMI_COLOANE.length - 1; i++) {
            x += LATIMI_COLOANE[i];
            continut.moveTo(x, y);
            continut.lineTo(x, y - inaltime);
        }
        continut.stroke();

        float textY = y - 17;
        for (String parte : denumire) {
            scrieText(continut, font, parte, MARGINE + 8, textY, MARIME_TEXT);
            textY -= PAS_LINIE;
        }
        x = MARGINE + LATIMI_COLOANE[0];
        for (int i = 1; i < valori.length; i++) {
            String text = curataText(valori[i]);
            float textX = x + 8;
            if (i == 1 || tip.areValoare()) {
                textX = x + LATIMI_COLOANE[i] - 8 - latimeText(font, text);
            }
            scrieText(continut, font, text, textX, y - 17, MARIME_TEXT);
            x += LATIMI_COLOANE[i];
        }
    }

    private List<String> imparteText(PDType0Font font, String text, float latime) throws IOException {
        List<String> linii = new ArrayList<>();
        String rest = curataText(text).trim();
        while (!rest.isEmpty()) {
            int sfarsit = rest.length();
            while (sfarsit > 1 && latimeText(font, rest.substring(0, sfarsit)) > latime) {
                sfarsit--;
            }
            if (sfarsit < rest.length()) {
                int spatiu = rest.lastIndexOf(' ', sfarsit);
                if (spatiu > 0) {
                    sfarsit = spatiu;
                }
            }
            linii.add(rest.substring(0, sfarsit).trim());
            rest = rest.substring(sfarsit).stripLeading();
        }
        if (linii.isEmpty()) {
            linii.add("");
        }
        return linii;
    }

    private float latimeText(PDType0Font font, String text) throws IOException {
        return font.getStringWidth(text) / 1000 * MARIME_TEXT;
    }

    private void scrieText(PDPageContentStream continut, PDType0Font font, String text,
                          float x, float y, float marime) throws IOException {
        continut.beginText();
        continut.setFont(font, marime);
        continut.newLineAtOffset(x, y);
        continut.showText(curataText(text));
        continut.endText();
    }

    private String curataText(String text) {
        if (text == null) {
            return "";
        }
        return text.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ');
    }

    private String formateazaNumar(BigDecimal valoare) {
        if (valoare == null) {
            return "";
        }
        return valoare.stripTrailingZeros().toPlainString().replace('.', ',');
    }
}
