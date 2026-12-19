package com.restaurant.controller;

import com.restaurant.constants.ConstantsMese;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import java.io.IOException;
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
import com.restaurant.api.ComandaApi;
import com.restaurant.controller.ComenziController;
import com.restaurant.controller.MeseController;
import com.restaurant.dto.ComandaDto;
import com.restaurant.model.Point;
import com.restaurant.model.Shape;
import com.restaurant.model.comanda.Comanda;
import com.restaurant.model.Circle;
import com.restaurant.model.Rectangle;
import com.restaurant.handler.ButtonHandler;
import com.restaurant.handler.CanvasMouseHandler;
import com.restaurant.handler.MenuHandler;
import com.restaurant.handler.ObjectsResizeHandler;

import javafx.scene.layout.AnchorPane;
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

        if (forma == null) {
            return;
        }

        //int rezultat = adaugaInRestaurant(forma);
        adaugaInRestaurant(forma);

        redrawRestaurant();
        //gestioneazaRezultat(rezultat, forma, point);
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
    //aceasta e metoda ce va deschide meniul comenzi 
    @FXML
    private void verificaComanda() {
        try {
            // 1. Verificăm dacă există un element selectat
            if (elementSelectat == null) {
                System.out.println("Nu este selectat niciun element.");
                return;
            }

            if (elementSelectat.getId() == null) {
                System.out.println("Elementul selectat nu are ID.");
                return;
            }

            // 2. Obținem comanda activă pentru masa selectată
            ComandaApi comandaApi = new ComandaApi();

            ComandaDto comandaDto =
                    comandaApi.getComandaActiva(elementSelectat.getId());

            if (comandaDto == null) {
                System.out.println("Masa nu are o comandă activă.");
                return;
            }

            Comanda comanda = comandaDto.toModel();

            // 3. Obținem scena actuală
            Scene scenaMese = btnVerificaComanda.getScene();

            System.out.println("\n========== DESCHIDERE COMENZI ==========");
            System.out.println("Scena Mese: "
                    + scenaMese.getWidth() + " x " + scenaMese.getHeight());

            System.out.println("Canvas: "
                    + restaurantCanvas.getWidth() + " x "
                    + restaurantCanvas.getHeight());

            System.out.println("CanvasPane: "
                    + canvasPane.getWidth() + " x "
                    + canvasPane.getHeight());

            // 4. Încărcăm interfața comenzilor
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                    "/com/restaurant/interfaces/comenzi.fxml"
                )
            );

            Parent root = loader.load();

            System.out.println("\n=== ROOT DUPĂ LOADER.LOAD() ===");
            System.out.println("Bounds: " + root.getBoundsInLocal());
            System.out.println("Layout: " + root.getLayoutBounds());

            // 5. Obținem controller-ul interfeței comenzilor
            ComenziController controller = loader.getController();

            // 6. Transmitem comanda primită de la backend
            controller.incarcaComanda(comanda);

            // Transmitem scena la care trebuie să revenim
            controller.setScenaMese(scenaMese);

            Stage stage = (Stage) scenaMese.getWindow();

            // 7. Creăm scena nouă la aceleași dimensiuni
            Scene scenaComenzi = new Scene(
                root,
                scenaMese.getWidth(),
                scenaMese.getHeight()
            );

            System.out.println("\n=== SCENA COMENZI ÎNAINTE DE ATAȘARE ===");
            System.out.println("Scene: "
                    + scenaComenzi.getWidth() + " x "
                    + scenaComenzi.getHeight());
            System.out.println("Root: " + root.getBoundsInLocal());

            // 8. Schimbăm scena
            stage.setScene(scenaComenzi);

            Platform.runLater(() -> {
                System.out.println("\n=== ÎNAINTE DE APPLY CSS / LAYOUT ===");
                System.out.println("Stage showing: " + stage.isShowing());
                System.out.println("Scena atașată: "
                        + (stage.getScene() == scenaComenzi));
                System.out.println("Root atașat la scenă: "
                        + (root.getScene() == scenaComenzi));
                System.out.println("Root visible: " + root.isVisible());

                root.applyCss();
                root.requestLayout();
                root.layout();

                System.out.println("\n=== DUPĂ APPLY CSS / LAYOUT ===");
                System.out.println("Root: " + root.getBoundsInLocal());
            });

            System.out.println("\n=== DUPĂ STAGE.SETSCENE() ===");
            System.out.println("Stage: "
                    + stage.getWidth() + " x " + stage.getHeight());
            System.out.println("Scene: "
                    + scenaComenzi.getWidth() + " x "
                    + scenaComenzi.getHeight());
            System.out.println("Root: " + root.getBoundsInLocal());

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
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


}