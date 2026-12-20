package com.restaurant.app.service;

import com.restaurant.app.dto.CiornaFacturaLinieResponse;
import com.restaurant.app.dto.CiornaFacturaRequest;
import com.restaurant.app.dto.CiornaFacturaResponse;
import com.restaurant.app.entity.Comanda;
import com.restaurant.app.entity.Comanda.StatusComanda;
import com.restaurant.app.entity.ComandaLinie;
import com.restaurant.app.entity.CiornaFactura;
import com.restaurant.app.entity.CiornaFacturaLinie;
import com.restaurant.app.repository.ComandaLinieRepository;
import com.restaurant.app.repository.ComandaRepository;
import com.restaurant.app.repository.CiornaFacturaRepository;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class CiornaFacturaService {

    private final ComandaRepository comandaRepository;
    private final ComandaLinieRepository comandaLinieRepository;
    private final CiornaFacturaRepository ciornaFacturaRepository;

    public CiornaFacturaService(
            ComandaRepository comandaRepository,
            ComandaLinieRepository comandaLinieRepository,
            CiornaFacturaRepository ciornaFacturaRepository) {

        this.comandaRepository = comandaRepository;
        this.comandaLinieRepository = comandaLinieRepository;
        this.ciornaFacturaRepository = ciornaFacturaRepository;
    }

    @Transactional
    public void salveazaCiorne(
            Long comandaId,
            List<CiornaFacturaRequest> ciorneRequest) {

        // 1. Verificăm dacă există comanda.
        Comanda comanda = comandaRepository.findById(comandaId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Comanda cu ID-ul " + comandaId + " nu există."
                )
            );

        // 2. Permitem salvarea ciornelor doar pentru comenzi deschise.
        if (comanda.getStatus() != StatusComanda.deschisa) {
            throw new IllegalStateException(
                "Nu se pot modifica ciornele unei comenzi care nu este deschisă."
            );
        }

        // O listă null este tratată ca o listă goală.
        if (ciorneRequest == null) {
            ciorneRequest = Collections.emptyList();
        }

        // 3. Încărcăm liniile reale ale comenzii.
        List<ComandaLinie> liniiComanda =
            comandaLinieRepository.findByComandaIdWithMeniu(comandaId);

        // Indexăm liniile după ID pentru acces rapid.
        Map<Long, ComandaLinie> liniiDupaId = new HashMap<>();

        for (ComandaLinie linie : liniiComanda) {
            liniiDupaId.put(linie.getId(), linie);
        }

        // 4. Validăm numerele ciornelor.
        Set<Integer> numereCiorne = new HashSet<>();

        for (CiornaFacturaRequest ciorna : ciorneRequest) {

            if (ciorna == null || ciorna.numarCiorna() == null
                    || ciorna.numarCiorna() <= 0) {
                throw new IllegalArgumentException(
                    "Fiecare ciornă trebuie să aibă un număr pozitiv."
                );
            }

            if (!numereCiorne.add(ciorna.numarCiorna())) {
                throw new IllegalArgumentException(
                    "Numărul ciornei " + ciorna.numarCiorna()
                    + " este folosit de mai multe ori."
                );
            }
        }

        // 5. Calculăm cantitățile repartizate în toate ciornele.
        Map<Long, BigDecimal> cantitatiRepartizate = new HashMap<>();

        for (CiornaFacturaRequest ciorna : ciorneRequest) {

            if (ciorna.linii() == null) {
                continue;
            }

            // Nu permitem aceeași linie de comandă de două ori
            // în interiorul aceleiași ciorne.
            Set<Long> liniiDinCiorna = new HashSet<>();

            for (CiornaFacturaRequest.CiornaFacturaLinieRequest linieRequest
                    : ciorna.linii()) {

                if (linieRequest == null
                        || linieRequest.comandaLinieId() == null) {
                    throw new IllegalArgumentException(
                        "O linie din ciornă nu are ID-ul liniei comandate."
                    );
                }

                Long comandaLinieId = linieRequest.comandaLinieId();

                if (!liniiDinCiorna.add(comandaLinieId)) {
                    throw new IllegalArgumentException(
                        "Aceeași linie de comandă apare de două ori "
                        + "în ciorna " + ciorna.numarCiorna() + "."
                    );
                }

                ComandaLinie linieComanda =
                    liniiDupaId.get(comandaLinieId);

                // Verificăm dacă linia aparține acestei comenzi.
                if (linieComanda == null) {
                    throw new IllegalArgumentException(
                        "Linia cu ID-ul " + comandaLinieId
                        + " nu aparține comenzii " + comandaId + "."
                    );
                }

                BigDecimal cantitate = linieRequest.cantitate();

                if (cantitate == null
                        || cantitate.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException(
                        "Cantitatea repartizată trebuie să fie pozitivă."
                    );
                }

                // Adunăm cantitatea repartizată în toate ciornele.
                cantitatiRepartizate.merge(
                    comandaLinieId,
                    cantitate,
                    BigDecimal::add
                );
            }
        }

        // 6. Verificăm să nu repartizăm mai mult decât s-a comandat.
        for (Map.Entry<Long, BigDecimal> entry
                : cantitatiRepartizate.entrySet()) {

            ComandaLinie linieComanda =
                liniiDupaId.get(entry.getKey());

            BigDecimal cantitateComandata = linieComanda.getCantitate();
            BigDecimal cantitateRepartizata = entry.getValue();

            if (cantitateRepartizata.compareTo(cantitateComandata) > 0) {
                throw new IllegalArgumentException(
                    "Cantitatea repartizată pentru produsul "
                    + linieComanda.getMeniu().getDenumire()
                    + " depășește cantitatea comandată."
                );
            }
        }

        // 7. Construim noile ciorne înainte să ștergem datele existente.
        List<CiornaFactura> ciorneNoi = new ArrayList<>();

        for (CiornaFacturaRequest ciornaRequest : ciorneRequest) {

            CiornaFactura ciorna = CiornaFactura.builder()
                .comanda(comanda)
                .numarCiorna(ciornaRequest.numarCiorna())
                .build();

            if (ciornaRequest.linii() != null) {

                for (CiornaFacturaRequest.CiornaFacturaLinieRequest linieRequest
                        : ciornaRequest.linii()) {

                    ComandaLinie linieComanda =
                        liniiDupaId.get(linieRequest.comandaLinieId());

                    CiornaFacturaLinie linieCiorna =
                        CiornaFacturaLinie.builder()
                            .ciornaFactura(ciorna)
                            .comandaLinie(linieComanda)
                            .denumireProdus(
                                linieComanda.getMeniu().getDenumire()
                            )
                            .cantitate(linieRequest.cantitate())
                            .pretUnitar(linieComanda.getPretUnitar())
                            .cotaTva(linieComanda.getCotaTva())
                            .build();

                    ciorna.getLinii().add(linieCiorna);
                }
            }

            ciorneNoi.add(ciorna);
        }

        // 8. Ștergem vechile ciorne și liniile lor.
        List<CiornaFactura> ciorneVechi =
            ciornaFacturaRepository.findByComandaIdOrderByNumarCiornaAsc(
                comandaId
            );

        ciornaFacturaRepository.deleteAll(ciorneVechi);

        // Important: ștergerea trebuie executată înainte de inserare,
        // deoarece numărul ciornei este unic în cadrul comenzii.
        ciornaFacturaRepository.flush();

        // 9. Salvăm setul nou.
        ciornaFacturaRepository.saveAll(ciorneNoi);
    }

    @Transactional(readOnly = true)
    public List<CiornaFacturaResponse> getCiorne(Long comandaId) {

        List<CiornaFactura> ciorne =
            ciornaFacturaRepository
                .findByComandaIdOrderByNumarCiornaAsc(comandaId);

        return ciorne.stream()
            .map(ciorna -> new CiornaFacturaResponse(
                ciorna.getId(),
                ciorna.getNumarCiorna(),
                ciorna.getCreatedAt(),
                ciorna.getUpdatedAt(),
                ciorna.getLinii().stream()
                    .map(linie -> new CiornaFacturaLinieResponse(
                        linie.getId(),
                        linie.getComandaLinie().getId(),
                        linie.getDenumireProdus(),
                        linie.getCantitate(),
                        linie.getPretUnitar(),
                        linie.getCotaTva()
                    ))
                    .toList()
            ))
            .toList();
    }
}