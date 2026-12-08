package com.alicya.propertytax;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public class PropertyTaxCalculator extends Application {

    // --------------------------------------------------
    // MANROPE FONT FAMILY
    // --------------------------------------------------

    private Font manropeRegular;
    private Font manropeMedium;
    private Font manropeSemiBold;
    private Font manropeBold;
    private Font manropeExtraBold;

    // --------------------------------------------------
    // ASSIGNMENT CALCULATION CONSTANTS
    // --------------------------------------------------

    private static final BigDecimal ASSESSMENT_RATE =
            new BigDecimal("0.60");

    private static final BigDecimal TAX_RATE =
            new BigDecimal("0.64");

    private static final BigDecimal ONE_HUNDRED =
            new BigDecimal("100");

    // --------------------------------------------------
    // INPUT AND RESULT CONTROLS
    // --------------------------------------------------

    private TextField propertyValueField;

    private Label assessmentValueLabel;
    private Label propertyTaxLabel;
    private Label errorLabel;

    // --------------------------------------------------
    // CURRENCY FORMATTER
    // --------------------------------------------------

    private final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(Locale.US);

    // --------------------------------------------------
    // APPLICATION START
    // --------------------------------------------------

    @Override
    public void start(Stage stage) {

        // Load custom fonts before creating UI components.
        loadManropeFonts();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");

        root.setTop(createHeader());
        root.setCenter(createMainContent());
        root.setBottom(createFooter());

        // Load the application stylesheet.
        var stylesheet = getClass().getResource("/styles.css");

        if (stylesheet == null) {
            throw new IllegalStateException(
                    "Cannot find styles.css in src/main/resources"
            );
        }

        Scene scene = new Scene(root, 1100, 720);
        scene.getStylesheets().add(stylesheet.toExternalForm());

        stage.setTitle("Property Tax Calculator");
        stage.setScene(scene);

        stage.setMinWidth(850);
        stage.setMinHeight(650);

        stage.centerOnScreen();
        stage.show();
    }

    // --------------------------------------------------
    // HEADER
    // --------------------------------------------------

    private VBox createHeader() {

        // House roof.
        Polygon roof = new Polygon(
                8.0, 24.0,
                32.0, 5.0,
                56.0, 24.0
        );

        roof.setFill(Color.TRANSPARENT);
        roof.setStroke(Color.WHITE);
        roof.setStrokeWidth(3.5);
        roof.setStrokeLineJoin(StrokeLineJoin.ROUND);

        // House body.
        Rectangle house = new Rectangle(
                15, 22, 34, 32
        );

        house.setFill(Color.TRANSPARENT);
        house.setStroke(Color.WHITE);
        house.setStrokeWidth(3.5);

        // Dollar sign.
        Text dollarSign = new Text("$");
        dollarSign.setX(22);
        dollarSign.setY(47);
        dollarSign.setFill(Color.WHITE);
        dollarSign.setFont(fontAtSize(manropeBold, 25));

        // Combine logo shapes.
        Group houseDollarLogo = new Group(
                roof,
                house,
                dollarSign
        );

        houseDollarLogo.setScaleX(0.78);
        houseDollarLogo.setScaleY(0.78);

        // Logo background.
        StackPane logoContainer = new StackPane(
                houseDollarLogo
        );

        logoContainer.getStyleClass().add("logo");

        logoContainer.setMinSize(58, 58);
        logoContainer.setPrefSize(58, 58);
        logoContainer.setMaxSize(58, 58);

        // Brand name.
        Label title = new Label("PROPERTY TAX");
        title.setFont(fontAtSize(manropeExtraBold, 30));
        title.getStyleClass().add("brand-title");

        Label subtitle = new Label("CALCULATION SYSTEM");
        subtitle.setFont(fontAtSize(manropeMedium, 13));
        subtitle.getStyleClass().add("brand-subtitle");

        VBox branding = new VBox(
                3,
                title,
                subtitle
        );

        branding.setAlignment(Pos.CENTER_LEFT);

        HBox brand = new HBox(
                14,
                logoContainer,
                branding
        );

        brand.setAlignment(Pos.CENTER_LEFT);

        // System status.
        Label status = new Label("● SYSTEM READY");

        status.getStyleClass().add("system-status");

        StackPane statusBox = new StackPane(status);

        statusBox.getStyleClass().add("system-ready-glow");

        statusBox.setPadding(new Insets(10, 16, 10, 16));

        BorderPane header = new BorderPane();

        header.setLeft(brand);
        header.setRight(statusBox);

        header.setAlignment(statusBox, Pos.CENTER_RIGHT);

        header.setPadding(
                new Insets(30, 55, 25, 55)
        );

        return new VBox(header);
    }

    // --------------------------------------------------
    // MAIN CONTENT
    // --------------------------------------------------

    private VBox createMainContent() {

        Label heading = new Label("Property Tax Calculator");

        heading.setFont(
                fontAtSize(manropeExtraBold, 30)
        );

        heading.getStyleClass().add("page-heading");

        Label description = new Label(
                "Calculate your property assessment value and estimated tax."
        );

        description.setFont(
                fontAtSize(manropeRegular, 13)
        );

        description.getStyleClass().add("page-description");

        VBox introduction = new VBox(
                8,
                heading,
                description
        );

        introduction.setAlignment(Pos.CENTER_LEFT);

        // Input and results sections.
        HBox calculatorSections = new HBox(
                25,
                createInputCard(),
                createResultsCard()
        );

        calculatorSections.setAlignment(Pos.TOP_CENTER);
        calculatorSections.setFillHeight(true);

        HBox.setHgrow(
                calculatorSections.getChildren().get(0),
                Priority.ALWAYS
        );

        HBox.setHgrow(
                calculatorSections.getChildren().get(1),
                Priority.ALWAYS
        );

        // Main content container.
        VBox content = new VBox(
                25,
                introduction,
                calculatorSections
        );

        content.setPadding(
                new Insets(20, 55, 30, 55)
        );

        content.setMaxWidth(1200);
        content.setAlignment(Pos.TOP_LEFT);

        return content;
    }

    // --------------------------------------------------
    // INPUT CARD
    // --------------------------------------------------

    private VBox createInputCard() {

        Label cardTitle = new Label("PROPERTY DETAILS");

        cardTitle.setFont(
                fontAtSize(manropeBold, 20)
        );

        cardTitle.getStyleClass().add("card-title");

        Label instruction = new Label(
                "Enter the actual market value of your property."
        );

        instruction.setFont(
                fontAtSize(manropeRegular, 13)
        );

        instruction.getStyleClass().add("card-description");
        instruction.setWrapText(true);

        Label inputLabel = new Label(
                "Actual Property Value ($)"
        );

        inputLabel.setFont(
                fontAtSize(manropeMedium, 14)
        );

        inputLabel.getStyleClass().add("field-label");

        // Property value input field.
        propertyValueField = new TextField();

        propertyValueField.setFont(
                fontAtSize(manropeSemiBold, 16)
        );

        propertyValueField.setPromptText("e.g. 10000");

        propertyValueField.getStyleClass().add("property-input");
        propertyValueField.setPrefHeight(50);

        // Press Enter to calculate.
        propertyValueField.setOnAction(
                event -> calculateTax()
        );

        // Error display.
        errorLabel = new Label();

        errorLabel.setFont(
                fontAtSize(manropeMedium, 13)
        );

        errorLabel.getStyleClass().add("error-message");
        errorLabel.setWrapText(true);

        // Calculate button.
        Button calculateButton = new Button(
                "Calculate Property Tax"
        );

        calculateButton.setFont(
                fontAtSize(manropeBold, 16)
        );

        calculateButton.getStyleClass().add("calculate-button");

        calculateButton.setMaxWidth(Double.MAX_VALUE);
        calculateButton.setPrefHeight(50);

        calculateButton.setOnAction(
                event -> calculateTax()
        );

        // Clear button.
        Button clearButton = new Button("Clear");

        clearButton.setFont(
                fontAtSize(manropeBold, 16)
        );

        clearButton.getStyleClass().add("clear-button");

        clearButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setPrefHeight(45);

        clearButton.setOnAction(
                event -> clearFields()
        );

        // Arrange input card components.
        VBox card = new VBox(
                18,
                cardTitle,
                instruction,
                inputLabel,
                propertyValueField,
                errorLabel,
                calculateButton,
                clearButton
        );

        card.getStyleClass().addAll(
                "glass-card",
                "input-card-glow"
        );

        card.setPadding(new Insets(28));
        card.setSpacing(17);
        card.setMinWidth(0);
        card.setPrefWidth(450);

        return card;
    }

    // --------------------------------------------------
    // RESULTS CARD
    // --------------------------------------------------

    private VBox createResultsCard() {

        Label cardTitle = new Label("CALCULATION RESULTS");

        cardTitle.setFont(
                fontAtSize(manropeBold, 20)
        );

        cardTitle.getStyleClass().add("card-title");

        // Assessment value heading.
        Label assessmentHeading = new Label(
                "ASSESSMENT VALUE"
        );

        assessmentHeading.setFont(
                fontAtSize(manropeSemiBold, 14)
        );

        assessmentHeading.getStyleClass().add("result-caption");

        // Assessment result.
        assessmentValueLabel = new Label("$0.00");

        assessmentValueLabel.setFont(
                fontAtSize(manropeExtraBold, 30)
        );

        assessmentValueLabel.getStyleClass().add("result-value");

        VBox assessmentResult = new VBox(
                10,
                assessmentHeading,
                assessmentValueLabel
        );

        assessmentResult.getStyleClass().add("result-card");
        assessmentResult.setPadding(new Insets(22));

        // Property tax heading.
        Label taxHeading = new Label("TOTAL PROPERTY TAX");

        taxHeading.setFont(
                fontAtSize(manropeSemiBold, 14)
        );

        taxHeading.getStyleClass().add("result-caption");

        // Property tax result.
        propertyTaxLabel = new Label("$0.00");

        propertyTaxLabel.setFont(
                fontAtSize(manropeExtraBold, 30)
        );

        propertyTaxLabel.getStyleClass().add("tax-result-value");

        VBox taxResult = new VBox(
                10,
                taxHeading,
                propertyTaxLabel
        );

        taxResult.getStyleClass().add("result-card");
        taxResult.setPadding(new Insets(22));

        // Explanation.
        Label note = new Label(
                "Your estimated property tax is calculated "
                        + "using the assessment value."
        );

        note.setFont(
                fontAtSize(manropeRegular, 13)
        );

        note.getStyleClass().add("card-description");
        note.setWrapText(true);

        // Arrange result card components.
        VBox card = new VBox(
                20,
                cardTitle,
                assessmentResult,
                taxResult,
                note
        );

        card.getStyleClass().add("glass-card");

        card.setPadding(new Insets(28));
        card.setMinWidth(0);
        card.setPrefWidth(450);

        return card;
    }

    // --------------------------------------------------
    // TAX CALCULATION
    // --------------------------------------------------

    private void calculateTax() {

        String input = propertyValueField.getText().trim();

        // Check for empty input.
        if (input.isEmpty()) {
            showError("Please enter the actual property value.");
            return;
        }

        try {

            // Remove commas before converting the input.
            String cleanedInput = input.replace(",", "");

            // Convert input to BigDecimal for accurate calculations.
            BigDecimal actualValue = new BigDecimal(cleanedInput);

            // Reject zero and negative values.
            if (actualValue.compareTo(BigDecimal.ZERO) <= 0) {

                showError(
                        "Property value must be greater than zero."
                );

                return;
            }

            // Assessment Value = Actual Value × 60%.
            BigDecimal assessmentValue = actualValue.multiply(
                    ASSESSMENT_RATE
            );

            // Property Tax = (Assessment Value / 100) × $0.64.
            BigDecimal propertyTax = assessmentValue
                    .multiply(TAX_RATE)
                    .divide(
                            ONE_HUNDRED,
                            2,
                            RoundingMode.HALF_UP
                    );

            // Display formatted results.
            assessmentValueLabel.setText(
                    formatCurrency(assessmentValue)
            );

            propertyTaxLabel.setText(
                    formatCurrency(propertyTax)
            );

            // Clear previous errors.
            errorLabel.setText("");

        } catch (NumberFormatException exception) {

            showError(
                    "Invalid input. Please enter a valid number."
            );

        } catch (ArithmeticException exception) {

            showError(
                    "Unable to calculate this value. Please check your input."
            );
        }
    }

    // --------------------------------------------------
    // CLEAR INPUTS AND RESULTS
    // --------------------------------------------------

    private void clearFields() {

        propertyValueField.clear();

        assessmentValueLabel.setText("$0.00");
        propertyTaxLabel.setText("$0.00");

        errorLabel.setText("");
    }

    // --------------------------------------------------
    // ERROR HANDLING
    // --------------------------------------------------

    private void showError(String message) {

        errorLabel.setText(message);

        assessmentValueLabel.setText("$0.00");
        propertyTaxLabel.setText("$0.00");
    }

    // --------------------------------------------------
    // CURRENCY FORMATTING
    // --------------------------------------------------

    private String formatCurrency(BigDecimal amount) {

        return currencyFormat.format(
                amount.setScale(2, RoundingMode.HALF_UP)
        );
    }

    // --------------------------------------------------
    // FOOTER
    // --------------------------------------------------

    private VBox createFooter() {

        Label footerText = new Label(
                "PROPERTY TAX CALCULATOR  |  "
                        + "ACCURATE • SIMPLE • RELIABLE"
        );

        footerText.getStyleClass().add("footer-text");

        Label developersText = new Label(
                "Made by Abass Bakie Sabo - 2425401106"
                        + "     |     Hilary Ampadu - 2425400906"
                        + "     |     Alhassan Jabir Baba - 2425403605"
                        + "     |     Abdul-Rahman Muaz Bance - 2425400196"
        );

        developersText.getStyleClass().add("footer-text");

        developersText.setStyle("-fx-font-size: 11px;");

        developersText.setTextAlignment(
                javafx.scene.text.TextAlignment.CENTER
        );

        VBox footerContent = new VBox(
                8,
                footerText,
                developersText
        );

        footerContent.setAlignment(Pos.CENTER);

        footerContent.setPadding(
                new Insets(18, 20, 22, 20)
        );

        return footerContent;
    }

    // --------------------------------------------------
    // MANROPE FONT LOADING
    // --------------------------------------------------

    private void loadManropeFonts() {

        manropeRegular = loadFont(
                "/fonts/Manrope-Regular.ttf", 13
        );

        manropeMedium = loadFont(
                "/fonts/Manrope-Medium.ttf", 14
        );

        manropeSemiBold = loadFont(
                "/fonts/Manrope-SemiBold.ttf", 16
        );

        manropeBold = loadFont(
                "/fonts/Manrope-Bold.ttf", 20
        );

        manropeExtraBold = loadFont(
                "/fonts/Manrope-ExtraBold.ttf", 30
        );
    }

    // Load an individual font file.
    private Font loadFont(String path, double size) {

        var stream = getClass().getResourceAsStream(path);

        // Check if font resource exists.
        if (stream == null) {

            throw new IllegalStateException(
                    "Font not found: " + path
            );
        }

        try (stream) {

            Font font = Font.loadFont(stream, size);

            // Check whether JavaFX loaded the font.
            if (font == null) {

                throw new IllegalStateException(
                        "Could not load font: " + path
                );
            }

            return font;

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Error loading font: " + path,
                    exception
            );
        }
    }

    // Apply a loaded Manrope font at a specific size.
    private Font fontAtSize(Font loadedFont, double size) {

        return Font.font(
                loadedFont.getName(),
                size
        );
    }

    // --------------------------------------------------
    // APPLICATION ENTRY POINT
    // --------------------------------------------------

    public static void main(String[] args) {

        launch(args);
    }
}
