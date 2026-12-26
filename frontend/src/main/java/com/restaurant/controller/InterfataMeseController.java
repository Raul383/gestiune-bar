package com.restaurant.controller;

import com.restaurant.constants.ConstantsMese;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.restaurant.App;
import com.restaurant.api.InterfataMeseApi;
import com.restaurant.api.MeseApi;
import com.restaurant.constants.ConstantsMese;
import com.restaurant.model.HartaRestaurant;
import com.restaurant.renderer.RestaurantRenderer;
import com.restaurant.renderer.RestaurantTransform;
import com.restaurant.utils.ButtonUtils;
import com.restaurant.utils.CanvasUtils;
import com.restaurant.utils.SliderUtils;
import com.restaurant.utils.ToggleUtils;

import com.restaurant.api.ApiComandaTest;
import com.restaurant.api.CiorneApi;
import com.restaurant.api.ComandaApi;
import com.restaurant.api.MasaApi;
import com.restaurant.controller.ComenziController;
import com.restaurant.controller.MeseController;
import com.restaurant.dto.ComandaDto;
import com.restaurant.dto.MasaConfiguratieRequest;
import com.restaurant.model.Point;
import com.restaurant.model.Shape;
import com.restaurant.model.comanda.CiornaFactura;
import com.restaurant.model.comanda.Comanda;
import com.restaurant.model.Circle;
import com.restaurant.model.Rectangle;
import com.restaurant.handler.ButtonHandler;
import com.restaurant.handler.CanvasMouseHandler;
import com.restaurant.handler.MenuHandler;
import com.restaurant.handler.ObjectsResizeHandler;

import javafx.scene.layout.AnchorPane;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


public class InterfataMeseController implements ConstantsMese {

    @FXML private AnchorPane canvasPane;
    @FXML private Canvas restaurantCanvas;
    @FXML private VBox menuPanel;
    @FXML private Label infoLabel;

    @FXML private ToggleButton btnSelect;
    @FXML private ToggleButton btnDraw;
    @FXML private Button btnResize;
    @FXML private Button btnSave;

    @FXML private VBox drawOptionsPanel;
    @FXML private ToggleButton btnCircle;
    @FXML private ToggleButton btnRectangle;
    @FXML private ToggleButton btnLockDrawing;
    @FXML private ToggleButton btnLockMove;
    @FXML private ToggleButton btnLockResize;

    @FXML private VBox circleParams;
    @FXML private VBox rectangleParams;
    @FXML private Slider sliderRaza;
    @FXML private Slider sliderLungime;
    @FXML private Slider sliderLatime;
    @FXML private Label labelRaza;
    @FXML private Label labelLungime;
    @FXML private Label labelLatime;

    @FXML private VBox resizeOptionsPanel;
    @FXML private VBox resizeCircleParams;
    @FXML private VBox resizeRectangleParams;

    @FXML private Slider sliderRazaResize;
    @FXML private Slider sliderLungimeResize;
    @FXML private Slider sliderLatimeResize;

    @FXML private RadioButton radioMasa;
    @FXML private RadioButton radioObstacol;

    @FXML private Button btnVerificaComanda;
    @FXML private ToggleButton btnAscundeMeniu;

    @FXML private ScrollPane menuScrollPane;
    @FXML private SplitPane mainSplitPane;

    private final ToggleGroup modeGroup = new ToggleGroup();
    private final ToggleGroup shapeGroup = new ToggleGroup();
    private final ToggleGroup tipGroup = new ToggleGroup();

    private final InterfataMeseApi interfataApi = new InterfataMeseApi();
    private final MeseApi meseApi = new MeseApi();
    private final MeseController meseController = new MeseController();
    private HartaRestaurant hartaRestaurant;
    private RestaurantTransform  restaurantTransform;
    private Shape elementSelectat;

    private ObjectsResizeHandler resizeHandler;

    private MenuHandler menuHandler;

    private static final double RESTAURANT_MARGIN = 5;

    @FXML
    public void initialize() {

        hartaRestaurant = interfataApi.loadRestaurant();


        CanvasUtils.bindSizeToPane(restaurantCanvas, canvasPane, this::redrawRestaurant);

        CanvasMouseHandler.getInstance().configure(
            restaurantCanvas,
            hartaRestaurant,
            null
        );
        
        //menuDivider = mainSplitPane.getDividers().get(0);

        menuHandler = new MenuHandler(
        mainSplitPane,
        menuScrollPane,
        btnAscundeMeniu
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
        incarcaMeseDinApi();
    }
    

    @FXML
    private void backToDashboard() throws IOException {
        App.setRoot("Dashboard");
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

        RestaurantRenderer.drawRestaurant(restaurantCanvas, hartaRestaurant, restaurantTransform, elementSelectat, CanvasMouseHandler.getInstance().getElementGhost(), RESTAURANT_MARGIN);
    }

    private void adaugaElement(Point point) {
        Shape forma = creeazaForma(point);

        if (forma == null) return;

        if (tipGroup.getSelectedToggle() == radioObstacol) {
            adaugaInRestaurant(forma);
            redrawRestaurant();
            return;
        }

        Task<MeseApi.MasaDto> task = new Task<>() {
            @Override
            protected MeseApi.MasaDto call() throws Exception {
                return new MasaApi().creeazaMasaNoua();
            }
        };

        task.setOnSucceeded(e -> {
            forma.setId(task.getValue().id());
            adaugaInRestaurant(forma);
            redrawRestaurant();
        });

        task.setOnFailed(e ->
            new Alert(Alert.AlertType.ERROR,
                "Nu s-a putut crea masa: " + task.getException().getMessage()
            ).showAndWait()
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void salveazaMese() {
        List<MasaConfiguratieRequest> configuratii = creeazaConfiguratii();

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                new MasaApi().salveazaConfiguratii(configuratii);
                return null;
            }
        };

        task.setOnSucceeded(e ->
                new Alert(Alert.AlertType.INFORMATION,
                        "Mesele au fost salvate cu succes!").showAndWait()
        );

        task.setOnFailed(e ->
                new Alert(Alert.AlertType.ERROR,
                        "Eroare la salvare: " + task.getException().getMessage()
                ).showAndWait()
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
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

    // metoda adaugata 28 NOV big 26
    private void selecteazaElement(Point point) {
        elementSelectat = hartaRestaurant.gasesteElementLa(
            point.getX(),
            point.getY()
        );

        resizeHandler.setElementSelectat(elementSelectat);

        resizeHandler.actualizeazaVizibilitateRedimensionare(elementSelectat, resizeOptionsPanel, resizeCircleParams, resizeRectangleParams);

        if (elementSelectat == null) {
            infoLabel.setText("Niciun element selectat.");
        } else {
            infoLabel.setText("Element selectat.");
        }

        redrawRestaurant();
    }

    // scris 4 DEC Big 26
    // modificat 20 DEC big 26
    //aceasta e metoda ce va deschide meniul comenzi 

    private record DateComanda(
            Comanda comanda,
            List<CiornaFactura> ciorne
    ) {}
    private void propuneComandaNoua(Long masaId) {
        Alert intrebare = new Alert(Alert.AlertType.CONFIRMATION,
                "Masa nu are o comandă activă. Deschizi una?",
                javafx.scene.control.ButtonType.YES,
                javafx.scene.control.ButtonType.NO);
        if (intrebare.showAndWait().orElse(null) != javafx.scene.control.ButtonType.YES) {
            return;
        }

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                new ComandaApi().deschideComanda(masaId);
                return null;
            }
        };
        task.setOnSucceeded(e -> verificaComanda());
        task.setOnFailed(e -> new Alert(Alert.AlertType.ERROR,
                "Comanda nu s-a putut deschide: " + task.getException().getMessage()).showAndWait());

        Thread fir = new Thread(task);
        fir.setDaemon(true);
        fir.start();
    }

    @FXML
    private void verificaComanda() {

        if (elementSelectat == null || elementSelectat.getId() == null) {
            System.out.println("Nu este selectată o masă validă.");
            return;
        }

        Long masaId = elementSelectat.getId();

        Scene scenaMese = btnVerificaComanda.getScene();
        Stage stage = (Stage) scenaMese.getWindow();

        btnVerificaComanda.setDisable(true);

        Task<DateComanda> task = new Task<>() {

            @Override
            protected DateComanda call() throws Exception {

                // 1. Obținem comanda activă
                ComandaApi comandaApi = new ComandaApi();

                ComandaDto comandaDto =
                        comandaApi.getComandaActiva(masaId);

                if (comandaDto == null) {
                    return null;
                }

                Comanda comanda = comandaDto.toModel();

                // 2. Obținem ciornele comenzii
                CiorneApi ciorneApi = new CiorneApi();

                List<CiornaFactura> ciorne =
                        ciorneApi.getCiorne(comanda.getId());

                return new DateComanda(comanda, ciorne);
            }
        };

        task.setOnSucceeded(event -> {

            btnVerificaComanda.setDisable(false);

            try {
                DateComanda date = task.getValue();

                if (date == null) {
                    propuneComandaNoua(masaId);
                    return;
                }

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource(
                                "/com/restaurant/interfaces/comenzi.fxml"
                        )
                );

                Parent root = loader.load();

                ComenziController controller = loader.getController();

                // Încărcăm întâi comanda, apoi ciornele
                controller.incarcaComanda(date.comanda());
                controller.incarcaCiorne(date.ciorne());

                controller.setScenaMese(scenaMese);
                controller.setMasaId(masaId);

                Scene scenaComenzi = new Scene(
                        root,
                        scenaMese.getWidth(),
                        scenaMese.getHeight()
                );

                stage.setScene(scenaComenzi);

            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        task.setOnFailed(event -> {

            btnVerificaComanda.setDisable(false);

            Throwable eroare = task.getException();

            eroare.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Eroare");
            alert.setHeaderText("Nu s-a putut încărca comanda.");
            alert.setContentText(eroare.getMessage());
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }


    private void incarcaMeseDinApi() {

        Task<List<MeseApi.MasaDto>> task = new Task<>() {
            @Override
            protected List<MeseApi.MasaDto> call() throws Exception {
                System.out.println(">>> Se execută GET /api/mese");
                return meseApi.getMese();
            }
        };

        task.setOnSucceeded(event -> {
            System.out.println(">>> Răspuns primit de la API: " + task.getValue().size() + " mese.");
            int numarMese = meseController.incarcaMese(
                    task.getValue(),
                    hartaRestaurant
            );

            infoLabel.setText(
                    "Au fost încărcate " + numarMese + " mese."
            );

            redrawRestaurant();
        });

        task.setOnFailed(event -> {
            infoLabel.setText("Eroare la încărcarea meselor.");

            Throwable eroare = task.getException();
            if (eroare != null) {
                eroare.printStackTrace();
            }
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private List<MasaConfiguratieRequest> creeazaConfiguratii() {
        List<MasaConfiguratieRequest> configuratii = new ArrayList<>();

        for (Shape forma : hartaRestaurant.getMese()) {
            if (forma instanceof Circle cerc) {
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


}