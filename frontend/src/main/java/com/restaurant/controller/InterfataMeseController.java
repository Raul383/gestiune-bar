package com.restaurant.controller;

import com.restaurant.constants.ConstantsMese;

import java.io.IOException;

import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.restaurant.App;

import com.restaurant.dto.MasaConfiguratieRequest;
import com.restaurant.dto.ObstacolConfiguratieRequest;

import com.restaurant.handler.ButtonHandler;
import com.restaurant.handler.CanvasMouseHandler;
import com.restaurant.handler.ComenziHandler;
import com.restaurant.handler.MeseHandler;
import com.restaurant.handler.ObjectsResizeHandler;
import com.restaurant.handler.ObstacoleHandler;
import com.restaurant.handler.RestaurantConfigHandler;

import com.restaurant.model.Circle;
import com.restaurant.model.HartaRestaurant;
import com.restaurant.model.Point;
import com.restaurant.model.Rectangle;
import com.restaurant.model.Shape;

import com.restaurant.renderer.RestaurantRenderer;
import com.restaurant.renderer.RestaurantTransform;
import com.restaurant.utils.ButtonUtils;
import com.restaurant.utils.CanvasUtils;
import com.restaurant.utils.SliderUtils;
import com.restaurant.utils.ToggleUtils;

import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.stage.Modality;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class InterfataMeseController implements ConstantsMese {

    @FXML private AnchorPane canvasPane;
    @FXML private Canvas restaurantCanvas;
    
    @FXML private Label infoLabel;

    // butoane meniu
    @FXML private ToggleButton btnSelect;
    @FXML private ToggleButton btnDraw;
    @FXML private Button btnResize;
    @FXML private Button btnSave;

    @FXML private Button btnStergeElement;
    @FXML private Button btnVerificaComanda;
    // butoane submeniu
    @FXML private ToggleButton btnAscundeMeniu;
    @FXML private ToggleButton btnCircle;
    @FXML private ToggleButton btnLockDrawing;
    @FXML private ToggleButton btnLockMove;
    @FXML private ToggleButton btnLockResize;
    @FXML private ToggleButton btnRectangle;

    @FXML private VBox circleParams;
    @FXML private VBox drawOptionsPanel;
    @FXML private VBox menuPanel;
    @FXML private VBox numeMasaPanel;
    @FXML private VBox rectangleParams;
    @FXML private VBox resizeCircleParams;
    @FXML private VBox resizeOptionsPanel;
    @FXML private VBox resizeRectangleParams;

    @FXML private Slider sliderLatime;
    @FXML private Slider sliderLatimeResize;
    @FXML private Slider sliderLungime;
    @FXML private Slider sliderLungimeResize;
    @FXML private Slider sliderRaza;
    @FXML private Slider sliderRazaResize;
    
    @FXML private Label labelLatime;
    @FXML private Label labelLungime;
    @FXML private Label labelRaza;

    @FXML private RadioButton radioMasa;
    @FXML private RadioButton radioObstacol;

    
    @FXML private SplitPane mainSplitPane;
    @FXML private ScrollPane menuScrollPane;

    @FXML private TextField txtNumeMasa;

    private final ToggleGroup modeGroup = new ToggleGroup();
    private final ToggleGroup shapeGroup = new ToggleGroup();
    private final ToggleGroup tipGroup = new ToggleGroup();

    private final ComenziHandler comenziHandler = new ComenziHandler();
    private final MeseHandler meseHandler = new MeseHandler();
    private final ObstacoleHandler obstacoleHandler = new ObstacoleHandler();
    private final RestaurantConfigHandler restaurantConfigHandler = new RestaurantConfigHandler();

    private boolean obstacoleIncarcate = false;
    private boolean meseIncarcate = false;
    private HartaRestaurant hartaRestaurant;
    private ObjectsResizeHandler resizeHandler;
    private RestaurantTransform  restaurantTransform;
    private Set<Long> meseCuComenziActive = new HashSet<>();
    private Shape elementSelectat;

    @FXML
    public void initialize() {
        
        ButtonHandler.configureMoveLock(btnLockMove, infoLabel);

        ButtonHandler.configureResizeLock(
            btnLockResize, infoLabel, resizeHandler
        );

        ButtonHandler.configureDrawingLock(btnLockDrawing, btnCircle, btnRectangle, sliderRaza, sliderLungime, sliderLatime, infoLabel);

        // Grupăm butoanele Select și Draw ca să fie mutual exclusive
        // utilizare dai grupul, dupa butonul default si dupa butoanele
        ButtonUtils.addToToggleGroup(modeGroup, btnSelect, btnSelect, btnDraw);

        // Grupăm butoanele de formă
        ButtonUtils.addToToggleGroup(shapeGroup, btnCircle, btnCircle, btnRectangle, btnLockDrawing);

        // Grup nou: Masă / Obstacol
        ButtonUtils.addToToggleGroup( tipGroup, radioMasa, radioMasa, radioObstacol);

        // legările pentru butoane pătrate
        ButtonUtils.makeSquare( btnSelect, btnDraw, btnResize, btnSave, btnCircle, btnRectangle);

        ButtonUtils.bindFontSizeToWidth(
            0.35,
            btnSelect, btnDraw, btnResize, btnSave, btnCircle, btnRectangle
        );
        // Ascultăm schimbările modului pentru a arăta/ascunde panoul de desen
        ToggleUtils.bindVisibilityToSelection(modeGroup, btnDraw, drawOptionsPanel);

        ToggleUtils.bindVisibilityToSelection(
            modeGroup,
            btnSelect,
            resizeOptionsPanel
        );

        // Ascultăm schimbările formei selectate
        ToggleUtils.bindTextToSelection(shapeGroup, infoLabel,
            Map.of(
                btnCircle, "Formă selectată: Cerc",
                btnRectangle, "Formă selectată: Pătrat",
                btnLockDrawing, "Desenatul este dezactivat"
                ));

        // Listener pentru feedback
        ToggleUtils.bindTextToSelection(tipGroup, infoLabel,
            Map.of(
                radioMasa, "Tip selectat: Masă",
                radioObstacol, "Tip selectat: Obstacol"
            )
        );

        // 4. Formă: Cerc vs Pătrat (care e vizibila)

        ToggleUtils.bindVisibilityToSelection(shapeGroup,
            Map.of(
                btnCircle, circleParams,
                btnRectangle, rectangleParams
            )
        );

        // 5. Slider-e: actualizează label-urile în timp real
        SliderUtils.bindValueToLabel(sliderRaza, labelRaza, "%.2f m");
        SliderUtils.bindValueToLabel(sliderLungime, labelLungime, "%.2f m");
        SliderUtils.bindValueToLabel(sliderLatime, labelLatime, "%.2f m");

        infoLabel.setText("Mod: Select. Alege o formă din canvas.");

        incarcaConfiguratieRestaurant();
    }
    
    private void incarcaConfiguratieRestaurant() {
        restaurantConfigHandler.incarcaConfiguratie(
                configuratie -> {
                    hartaRestaurant = configuratie;

                    configureazaHarta();
                    incarcaMeseDinApi();
                    incarcaObstacoleDinApi();
                    incarcaMeseCuComenziActive();
                },

                eroare -> new Alert(
                        Alert.AlertType.ERROR,
                        "Nu s-a putut încărca configurația restaurantului: " + eroare.getMessage()
                ).showAndWait()
        );
    }

    private void configureazaHarta() {

        CanvasUtils.bindSizeToPane(
                restaurantCanvas,
                canvasPane,
                this::redrawRestaurant
        );

        CanvasMouseHandler.getInstance().configure(
                restaurantCanvas,
                hartaRestaurant,
                null
        );

        resizeHandler = new ObjectsResizeHandler(
                hartaRestaurant,
                this::redrawRestaurant
        );

        resizeHandler.configure(
                sliderRazaResize,
                sliderLungimeResize,
                sliderLatimeResize
        );

        restaurantCanvas.setOnMouseClicked(event -> {
            if (restaurantTransform == null) return;

            Point point = restaurantTransform.pixelsToMeters(
                    event.getX(),
                    event.getY()
            );

            if (btnDraw.isSelected()) {
                adaugaElement(point);
            } else if (btnSelect.isSelected()) {
                selecteazaElement(point);
            }
        });
    }

    @FXML
    private void backToDashboard() throws IOException {
        App.setRoot("Dashboard");
    }

    @FXML
    private void modificaNumeMasa() {

        if (elementSelectat == null ||
                !hartaRestaurant.getMese().contains(elementSelectat)) {
            return;
        }

        String numeNou = txtNumeMasa.getText().trim();

        if (numeNou.isBlank()) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Introdu un nume pentru masă."
            ).showAndWait();
            return;
        }

        if (numeNou.length() > 50) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Numele poate avea maximum 50 de caractere."
            ).showAndWait();
            return;
        }

        Long masaId = elementSelectat.getId();

        meseHandler.actualizeazaNume(
                masaId,
                numeNou,

                () -> {
                    elementSelectat.setNume(numeNou);
                    redrawRestaurant();
                    infoLabel.setText("Numele mesei a fost modificat.");
                },

                eroare -> new Alert(
                        Alert.AlertType.ERROR,
                        "Nu s-a putut modifica numele mesei: "
                                + eroare.getMessage()
                ).showAndWait()
        );
    }

    @FXML
    private void redimensioneazaRestaurant() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/restaurant/interfaces/ConfiguratieRestaurant.fxml"
                    )
            );

            Parent root = loader.load();

            ConfiguratieRestaurantController controller =
                    loader.getController();

            controller.seteazaDimensiuni(
                    hartaRestaurant.getLungime(),
                    hartaRestaurant.getInaltime()
            );

            Stage stage = new Stage();
            stage.setTitle("Configurație restaurant");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            if (!controller.isConfirmat()) {
                return;
            }

            double lungimeNoua = controller.getLungime();
            double inaltimeNoua = controller.getInaltime();

            List<Shape> elementeIesite = hartaRestaurant.elementeInAfara( lungimeNoua, inaltimeNoua );

            List<Shape> meseIesite = elementeIesite.stream()
                    .filter(element -> hartaRestaurant.getMese().contains(element))
                    .toList();

            restaurantConfigHandler.salveazaRedimensionare(
                    meseIesite,
                    lungimeNoua,
                    inaltimeNoua,

                    rezultat -> {
                        List<Shape> eliminate = hartaRestaurant.setRestaurantDimensionsSoft(lungimeNoua, inaltimeNoua);

                        redrawRestaurant();

                        infoLabel.setText(
                                "Restaurantul a fost redimensionat. " + eliminate.size()
                                + " elemente au fost eliminate de pe hartă."
                        );
                    },

                    mesaj -> new Alert(
                            Alert.AlertType.WARNING,
                            "Redimensionarea nu este posibilă. " + mesaj
                    ).showAndWait(),

                    eroare -> new Alert(
                            Alert.AlertType.ERROR,
                            "Eroare la salvarea configurației: " + eroare.getMessage()
                    ).showAndWait()
            );

        } catch (IOException e) {
            new Alert(
                    Alert.AlertType.ERROR,
                    "Nu s-a putut deschide fereastra: " + e.getMessage()
            ).showAndWait();
        }
    }

    @FXML
    private void salveazaElemente() {

        if (!meseIncarcate || !obstacoleIncarcate) {
            new Alert(
                    Alert.AlertType.ERROR,
                    "Mesele sau obstacolele nu au fost încărcate. Salvarea a fost anulată."
            ).showAndWait();
            return;
        }

        List<MasaConfiguratieRequest> configuratiiMese = creeazaConfiguratii();
        List<ObstacolConfiguratieRequest> configuratiiObstacole =
                creeazaConfiguratiiObstacole();

        restaurantConfigHandler.salveazaElemente(
                configuratiiMese,
                configuratiiObstacole,

                () -> new Alert(
                        Alert.AlertType.INFORMATION,
                        "Mesele și obstacolele au fost salvate cu succes!"
                ).showAndWait(),

                eroare -> new Alert(
                        Alert.AlertType.ERROR,
                        "Eroare la salvare: " + eroare.getMessage()
                ).showAndWait()
        );
    }

    @FXML
    private void stergeElementSelectat() {

        if (elementSelectat == null) return;

        Alert confirmare = new Alert(Alert.AlertType.CONFIRMATION);
        confirmare.setTitle("Ștergere element");
        confirmare.setHeaderText("Ești sigur că vrei să ștergi acest element?");
        confirmare.setContentText(
                "Elementul va fi eliminat de pe hartă și din baza de date la următoarea salvare."
        );

        if (confirmare.showAndWait().orElse(null) != ButtonType.OK) return;

        if (hartaRestaurant.getMese().contains(elementSelectat)) {
            hartaRestaurant.getMese().remove(elementSelectat);
            infoLabel.setText("Masa a fost eliminată de pe hartă.");

        } else if (hartaRestaurant.getObstacole().contains(elementSelectat)) {
            hartaRestaurant.getObstacole().remove(elementSelectat);
            infoLabel.setText("Obstacolul a fost eliminat de pe hartă.");

        } else {
            return;
        }

        elementSelectat = null;
        resizeHandler.setElementSelectat(null);
        btnStergeElement.setDisable(true);

        redrawRestaurant();
    }

    @FXML
    private void verificaComanda() {

        if (elementSelectat == null ||
                !hartaRestaurant.getMese().contains(elementSelectat) ||
                elementSelectat.getId() == null) {
            System.out.println("Nu este selectată o masă validă.");
            return;
        }

        Long masaId = elementSelectat.getId();

        Scene scenaMese = btnVerificaComanda.getScene();
        Stage stage = (Stage) scenaMese.getWindow();

        btnVerificaComanda.setDisable(true);

        comenziHandler.incarcaComanda(
                masaId,

                date -> {
                    btnVerificaComanda.setDisable(false);

                    if (date == null) {
                        propuneComandaNoua(masaId);
                        return;
                    }

                    try {
                        FXMLLoader loader = new FXMLLoader(
                                getClass().getResource(
                                        "/com/restaurant/interfaces/comenzi.fxml"
                                )
                        );

                        Parent root = loader.load();

                        ComenziController controller = loader.getController();

                        controller.incarcaComanda(date.comanda());
                        controller.incarcaCiorne(date.ciorne());
                        controller.setScenaMese(scenaMese);
                        controller.setMasaId(masaId);

                        controller.setLaFinalizareCuSucces(this::incarcaMeseCuComenziActive);

                        stage.setScene(new Scene(
                                root,
                                scenaMese.getWidth(),
                                scenaMese.getHeight()
                        ));

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                },

                eroare -> {
                    btnVerificaComanda.setDisable(false);

                    eroare.printStackTrace();

                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Eroare");
                    alert.setHeaderText("Nu s-a putut încărca comanda.");
                    alert.setContentText(eroare.getMessage());
                    alert.showAndWait();
                }
        );
    }

    private void adaugaElement(Point point) {
        Shape forma = creeazaForma(point);

        if (forma == null) return;

        if (tipGroup.getSelectedToggle() == radioObstacol) {

            obstacoleHandler.creeazaObstacol(
                    dto -> {
                        forma.setId(dto.id());
                        adaugaInRestaurant(forma);
                        redrawRestaurant();
                    },

                    eroare -> new Alert(
                            Alert.AlertType.ERROR,
                            "Nu s-a putut crea obstacolul: " + eroare.getMessage()
                    ).showAndWait()
            );

            return;
        }else if (tipGroup.getSelectedToggle() == radioMasa) {

            meseHandler.creeazaMasa(
                    dto -> {
                        forma.setId(dto.id());
                        adaugaInRestaurant(forma);
                        redrawRestaurant();
                    },

                    eroare -> new Alert(
                            Alert.AlertType.ERROR,
                            "Nu s-a putut crea masa: " + eroare.getMessage()
                    ).showAndWait()
            );
        } else {
            System.out.println("Ai apasat cand nici un radio nu e activat ceea ce ar trebui sa fie imposibil");
        }
    }

    private int adaugaInRestaurant(Shape forma) {
        Toggle tipSelectat = tipGroup.getSelectedToggle();

        if (tipSelectat == radioMasa) {
            return hartaRestaurant.addMasa(forma);
        }

        if (tipSelectat == radioObstacol) {
            return hartaRestaurant.addObstacol(forma);
        }

        return -1;
    }

    private List<MasaConfiguratieRequest> creeazaConfiguratii() {
        List<MasaConfiguratieRequest> configuratii = new ArrayList<>();

        for (Shape forma : hartaRestaurant.getMese()) {
            if (forma instanceof Circle cerc) {
                if (cerc.getRadius() < 0.1) {
                    continue;
                }
                configuratii.add(new MasaConfiguratieRequest(
                        cerc.getId(),
                        "CERC",
                        BigDecimal.valueOf(cerc.getX()),
                        BigDecimal.valueOf(cerc.getY()),
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        BigDecimal.valueOf(cerc.getRadius())
                ));
            } else if (forma instanceof Rectangle dreptunghi) {
                if (dreptunghi.getWidth() < 0.1 || dreptunghi.getLength() < 0.1) {
                    continue;
                }
                configuratii.add(new MasaConfiguratieRequest(
                        dreptunghi.getId(),
                        "DREPTUNGHI",
                        BigDecimal.valueOf(dreptunghi.getXMin()),
                        BigDecimal.valueOf(dreptunghi.getYMin()),
                        BigDecimal.valueOf(dreptunghi.getWidth()),
                        BigDecimal.valueOf(dreptunghi.getLength()),
                        BigDecimal.ZERO
                ));
            }
        }

        return configuratii;
    }

    private List<ObstacolConfiguratieRequest> creeazaConfiguratiiObstacole() {

        List<ObstacolConfiguratieRequest> configuratii = new ArrayList<>();

        for (Shape forma : hartaRestaurant.getObstacole()) {

            if (forma instanceof Circle cerc) {
                if (cerc.getRadius() < 0.1) continue;

                configuratii.add(new ObstacolConfiguratieRequest(
                        cerc.getId(), "CERC",
                        BigDecimal.valueOf(cerc.getX()),
                        BigDecimal.valueOf(cerc.getY()),
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        BigDecimal.valueOf(cerc.getRadius())
                ));

            } else if (forma instanceof Rectangle dreptunghi) {
                if (dreptunghi.getWidth() < 0.1 ||
                        dreptunghi.getLength() < 0.1) continue;

                configuratii.add(new ObstacolConfiguratieRequest(
                        dreptunghi.getId(), "DREPTUNGHI",
                        BigDecimal.valueOf(dreptunghi.getXMin()),
                        BigDecimal.valueOf(dreptunghi.getYMin()),
                        BigDecimal.valueOf(dreptunghi.getWidth()),
                        BigDecimal.valueOf(dreptunghi.getLength()),
                        BigDecimal.ZERO
                ));
            }
        }

        return configuratii;
    }

    private Shape creeazaForma(Point point) {
        Toggle formaSelectata = shapeGroup.getSelectedToggle();

        Shape returnedShape = null;

        if (formaSelectata == btnCircle) {
            double raza = sliderRaza.getValue();
            returnedShape = new Circle(point, raza);
        }

        if (formaSelectata == btnRectangle) {
            double lungime = sliderLungime.getValue();
            double inaltime = sliderLatime.getValue();

            returnedShape = new Rectangle(
                point.getX() - lungime / 2,
                point.getY() - inaltime / 2,
                point.getX() + lungime / 2,
                point.getY() + inaltime / 2
            );
        }

        return returnedShape;
    }

    // scris 4 DEC Big 26
    // modificat 20 DEC big 26
    //aceasta e metoda ce va deschide meniul comenzi 

    private void propuneComandaNoua(Long masaId) {
        Alert intrebare = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Masa nu are o comandă activă. Deschizi una?",
                ButtonType.YES,
                ButtonType.NO
        );

        if (intrebare.showAndWait().orElse(null) != ButtonType.YES) {
            return;
        }

        comenziHandler.deschideComanda(
                masaId,
                () -> {
                    incarcaMeseCuComenziActive();
                    verificaComanda();
                },
                eroare -> new Alert(
                        Alert.AlertType.ERROR,
                        "Comanda nu s-a putut deschide: " + eroare.getMessage()
                ).showAndWait()
        );
    }

    // metoda scrisa 28 Nov Big 26
    private void redrawRestaurant() {
        if (hartaRestaurant == null) {
            return;
        }

        if (restaurantCanvas.getWidth() <= 0 ||
            restaurantCanvas.getHeight() <= 0) {
            return;
        }

        restaurantTransform = new RestaurantTransform(
            restaurantCanvas.getWidth(),
            restaurantCanvas.getHeight(),
            hartaRestaurant.getLungime(),
            hartaRestaurant.getInaltime(),
            ConstantsMese.RESTAURANT_MARGIN
        );

        CanvasMouseHandler.getInstance().setRestaurantTransform(restaurantTransform);
        CanvasMouseHandler.getInstance().setMeseCuComenziActive(meseCuComenziActive);

        RestaurantRenderer.drawRestaurant(restaurantCanvas, hartaRestaurant, restaurantTransform, elementSelectat, CanvasMouseHandler.getInstance().getElementGhost(), meseCuComenziActive, RESTAURANT_MARGIN);
    }

    // metoda adaugata 28 NOV big 26
    private void selecteazaElement(Point point) {
        elementSelectat = hartaRestaurant.gasesteElementLa(
            point.getX(),
            point.getY()
        );

        btnStergeElement.setDisable(elementSelectat == null);

        boolean esteMasa = elementSelectat != null
                && hartaRestaurant.getMese().contains(elementSelectat);

        numeMasaPanel.setVisible(esteMasa);
        numeMasaPanel.setManaged(esteMasa);

        if (esteMasa) {
            txtNumeMasa.setText(elementSelectat.getNume());
        } else {
            txtNumeMasa.clear();
        }

        resizeHandler.setElementSelectat(elementSelectat);

        resizeHandler.actualizeazaVizibilitateRedimensionare(elementSelectat, resizeOptionsPanel, resizeCircleParams, resizeRectangleParams);

        if (elementSelectat == null) {
            infoLabel.setText("Niciun element selectat.");
        } else {
            infoLabel.setText("Element selectat.");
        }

        redrawRestaurant();
    }

    private void incarcaMeseCuComenziActive() {
        comenziHandler.incarcaMeseCuComenziActive(
                mese -> {
                    meseCuComenziActive = new HashSet<>(mese);
                    redrawRestaurant();
                },
                eroare -> System.out.println(
                        "Eroare la încărcarea comenzilor active: "
                                + eroare.getMessage()
                )
        );
    }

    private void incarcaMeseDinApi() {
        meseIncarcate = false;
        meseHandler.incarcaMese(
                hartaRestaurant,

                numarMese -> {
                    meseIncarcate = true;
                    infoLabel.setText(
                            "Au fost încărcate " + numarMese + " mese."
                    );
                    redrawRestaurant();
                },

                eroare -> {
                    meseIncarcate = false;
                    infoLabel.setText("Eroare la încărcarea meselor.");
                    eroare.printStackTrace();
                }
        );
    }

    private void incarcaObstacoleDinApi() {
        obstacoleIncarcate = false;

        obstacoleHandler.incarcaObstacole(
                hartaRestaurant,

                numarObstacole -> {
                    obstacoleIncarcate = true;
                    infoLabel.setText(
                            "Au fost încărcate " + numarObstacole + " obstacole."
                    );
                    redrawRestaurant();
                },

                eroare -> {
                    obstacoleIncarcate = false;
                    infoLabel.setText("Eroare la încărcarea obstacolelor.");
                    eroare.printStackTrace();
                }
        );
    }

}

//aprox 27,36 linii pe metoda
