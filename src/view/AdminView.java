package view;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Window;
import javafx.util.StringConverter;
import model.AdminSummary;
import model.AppState;
import model.LanguageInfo;
import model.ProgrammingLanguages;
import model.Role;
import model.RoleInfo;
import model.SystemStatus;
import model.TeacherAccount;
import model.Tone;
import model.UserAccount;
import model.UserInfo;
import view.components.Alerts;
import view.components.Icons;
import view.components.TopBar;
import view.components.Ui;

import java.util.ArrayList;
import java.util.List;

/** Administrator workspace: users, teachers, roles and supervision. */
public class AdminView extends BorderPane {

    public interface Listener {
        void onNavigate(String page);

        void onLogout();

        void onAddUser(String name, String username, String password, Role role,
                       String track, List<String> languages);

        void onEditUser(String username, String name, String password, String status,
                        String track, List<String> languages);

        void onDeleteUser(String username);

        void onAddTeacher(String name, String username, String password, List<String> languages);

        void onEditTeacher(String username, String name, List<String> languages);

        void onDeleteTeacher(String username);

        void onAddLanguage(String code, String label);
    }

    private final TopBar topBar;
    private Listener listener;

    public AdminView() {
        getStyleClass().add("app-bg");
        topBar = new TopBar("Administrateur",
                new String[]{"Tableau de bord", "Utilisateurs", "Enseignants", "Supervision"},
                new String[]{"Tableau de bord", "Utilisateurs", "Enseignants", "Supervision"},
                new String[]{"home", "users", "graduation", "activity"},
                "Apprendre. Pratiquer. Progresser.", this::requestNavigate, this::requestLogout);
        setTop(topBar);
        getChildren().add(0, Ui.codeDecorations());
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setSelectedPage(String page) {
        topBar.setSelected(page);
    }

    /* =========================================================== DASHBOARD */
    public void showDashboard(AdminSummary summary) {
        HBox header = Ui.hbox(18,
                Ui.vbox(4,
                        Ui.label("Bonjour, " + summary.name() + " !", "title-xl"),
                        Ui.label("Voici la santé de la plateforme et les derniers comptes créés.",
                                "muted")),
                Ui.grow(),
                identity(summary.name(), "Administrateur"));

        VBox hero = hero();
        HBox stats = Ui.hbox(14);
        List<String> icons = List.of("users", "graduation", "user", "shield");
        for (int i = 0; i < summary.stats().size(); i++) {
            HBox card = Ui.statCard(summary.stats().get(i), icons.get(Math.min(i, icons.size() - 1)));
            HBox.setHgrow(card, Priority.ALWAYS);
            stats.getChildren().add(card);
        }

        VBox users = recentUsers(summary.recentUsers());
        VBox quick = quickActions();
        HBox top = Ui.hbox(16, users, quick);
        HBox.setHgrow(users, Priority.ALWAYS);
        quick.setMinWidth(300);
        quick.setPrefWidth(320);

        VBox page = Ui.page(null, null, null, header, hero, stats, top);
        page.setSpacing(18);
        page.setPadding(new Insets(0, 34, 34, 34));
        setPage(page);
    }

    private HBox identity(String name, String role) {
        String initials = initials(name);
        Label initial = Ui.label(initials, "title-sm");
        initial.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        StackPane avatar = new StackPane(initial);
        avatar.setStyle("-fx-background-color: -moss; -fx-background-radius: 999;");
        avatar.setMinSize(42, 42);
        avatar.setPrefSize(42, 42);
        avatar.setMaxSize(42, 42);
        VBox texts = Ui.vbox(1, Ui.label(name, "title-sm"), Ui.label(role, "muted"));
        HBox box = Ui.hbox(10, avatar, texts);
        box.getStyleClass().add("card-flat");
        box.setPadding(new Insets(8, 12, 8, 8));
        return box;
    }

    private String initials(String name) {
        if (name == null || name.isBlank()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        String result = parts[0].substring(0, 1);
        if (parts.length > 1) {
            result += parts[parts.length - 1].substring(0, 1);
        }
        return result.toUpperCase();
    }

    private VBox hero() {
        Label eyebrow = Ui.label("ADMINISTRATION", "on-dark-eyebrow");
        Label title = Ui.label("Pilotez CODISCO\nen un coup d'œil", "hero-title");
        title.setStyle("-fx-font-size: 32px; -fx-line-spacing: 2;");
        Label sub = Ui.label("Gérez les comptes, attribuez les langages aux enseignants et "
                + "gardez la plateforme sous contrôle depuis un espace unique.", "hero-sub");
        sub.setWrapText(true);
        sub.setMaxWidth(470);

        Button users = Ui.button("Gérer les utilisateurs", "wheat-button");
        users.setGraphic(Icons.icon("users", 15, "#1A1210"));
        users.setOnAction(e -> requestNavigate("Utilisateurs"));

        Button teachers = Ui.button("Voir les enseignants");
        teachers.setStyle("-fx-background-color: rgba(252,250,245,0.16); -fx-text-fill: #F5F0E8;");
        teachers.setGraphic(Icons.icon("arrow-right", 15, "#FFFFFF"));
        teachers.setOnAction(e -> requestNavigate("Enseignants"));

        VBox left = Ui.vbox(12, eyebrow, title, sub, Ui.hbox(10, users, teachers));
        left.setMaxWidth(570);

        VBox code = Ui.vbox(5,
                Ui.hbox(6, dot(), dot(), dot()),
                Ui.label("// supervision", "code-line"),
                Ui.label("comptes.activer();", "code-accent"),
                Ui.label("langages.attribuer();", "code-line"),
                Ui.label("plateforme.surveiller();", "code-warm"));
        code.getStyleClass().add("code-window");
        code.setMinWidth(260);
        code.setPrefWidth(300);
        code.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);

        HBox content = Ui.hbox(26, left, Ui.grow(), code);
        content.setAlignment(Pos.CENTER_LEFT);

        Pane decorations = new Pane();
        decorations.setPickOnBounds(false);
        decorations.setMouseTransparent(true);
        Text d1 = decorText("{ }", 0.07);
        d1.setLayoutX(30); d1.setLayoutY(60);
        d1.setRotate(-8);
        Text d2 = decorText("</>", 0.06);
        d2.setLayoutX(700); d2.setLayoutY(40);
        d2.setRotate(6);
        Text d3 = decorText(";", 0.08);
        d3.setLayoutX(760); d3.setLayoutY(180);
        d3.setRotate(12);
        decorations.getChildren().addAll(d1, d2, d3);

        StackPane hero = new StackPane(decorations, content);
        hero.getStyleClass().add("hero");
        hero.setAlignment(Pos.CENTER_LEFT);
        return new VBox(hero);
    }

    private Text decorText(String symbol, double opacity) {
        Text t = new Text(symbol);
        t.setFill(Color.rgb(255, 255, 255, opacity));
        t.setFont(Font.font("Consolas", FontWeight.BOLD, 96));
        return t;
    }

    private javafx.scene.shape.Circle dot() {
        return new javafx.scene.shape.Circle(4, javafx.scene.paint.Color.web("#E5A93C"));
    }

    private VBox recentUsers(List<UserInfo> users) {
        VBox card = Ui.card(
                Ui.hbox(10, Icons.icon("users", 17, "#4A7C59"),
                        Ui.label("Derniers inscrits", "title-sm"), Ui.grow(),
                        Ui.textButton("Tout voir", () -> requestNavigate("Utilisateurs"))),
                Ui.divider());
        if (users.isEmpty()) {
            card.getChildren().add(Ui.empty("Aucun utilisateur."));
            return card;
        }
        for (UserInfo user : users.stream().limit(5).toList()) {
            Label name = Ui.label(user.name(), "body");
            name.setStyle("-fx-font-weight: bold;");
            HBox row = Ui.hbox(10,
                    Ui.vbox(1, name, Ui.label(user.username(), "muted")),
                    Ui.grow(),
                    Ui.badge(user.role(), roleBadge(user.role())),
                    Ui.badge(user.status(), statusBadge(user.status())));
            row.setPadding(new Insets(4, 0, 4, 0));
            card.getChildren().add(row);
        }
        return card;
    }

    private VBox statusesCard(List<SystemStatus> statuses) {
        VBox card = Ui.card(
                Ui.hbox(10, Icons.icon("activity", 17, "#4A7C59"),
                        Ui.label("État de la plateforme", "title-sm")),
                Ui.divider());
        for (SystemStatus status : statuses) {
            Label value = Ui.label(status.status(), "body");
            value.setWrapText(true);
            value.setMaxWidth(150);
            value.setAlignment(Pos.CENTER_RIGHT);
            HBox row = Ui.hbox(10,
                    Ui.toneDot(status.tone()),
                    Ui.label(status.label(), "muted"),
                    Ui.grow(),
                    value);
            row.setPadding(new Insets(3, 0, 3, 0));
            card.getChildren().add(row);
        }
        return card;
    }

    private VBox platformLanguagesCard(List<LanguageInfo> languages) {
        Button add = Ui.secondary("Ajouter un langage", "plus",
                () -> languageDialog(languages));
        add.setMaxWidth(Double.MAX_VALUE);
        VBox card = Ui.card(
                Ui.hbox(10, Icons.icon("layers", 17, "#4A7C59"),
                        Ui.label("Langages de la plateforme", "title-sm"), Ui.grow()),
                Ui.label("Le catalogue des langages que vous pouvez attribuer aux enseignants.",
                        "muted"),
                Ui.divider());
        if (languages.isEmpty()) {
            card.getChildren().add(Ui.empty("Aucun langage dans le catalogue."));
        }
        for (LanguageInfo language : languages) {
            card.getChildren().add(Ui.hbox(10,
                    Ui.toneDot(Tone.GREEN),
                    Ui.vbox(1, Ui.label(language.label(), "body"),
                            Ui.label(language.code(), "muted")),
                    Ui.grow(),
                    Ui.badge("Au catalogue", "badge-muted")));
        }
        card.getChildren().addAll(Ui.divider(), add);
        return card;
    }

    private void languageDialog(List<LanguageInfo> languages) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nouveau langage");
        dialog.setHeaderText("Ajouter un langage au catalogue");
        styleDialog(dialog);

        TextField label = new TextField();
        label.setPromptText("Nom du langage");
        label.getStyleClass().add("field");

        TextField code = new TextField();
        code.setPromptText("Code technique, ex. rust");
        code.getStyleClass().add("field");

        VBox form = Ui.vbox(12,
                Ui.formField("NOM DU LANGAGE", label),
                Ui.formField("CODE", code),
                Ui.banner("Le langage sera disponible pour les enseignants. "
                        + "Les étudiants le verront dès qu'un enseignant l'enseignera.", true));
        form.setPadding(new Insets(12, 4, 4, 4));
        form.setPrefWidth(430);

        dialog.getDialogPane().setContent(Ui.dialogContent(form));
        ButtonType save = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        Node saveButton = dialog.getDialogPane().lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            String labelText = label.getText() == null ? "" : label.getText().trim();
            String codeText = code.getText() == null ? "" : code.getText().trim();
            if (labelText.isEmpty() || codeText.isEmpty()) {
                event.consume();
                Alerts.error(dialog.getDialogPane(),
                        "Le nom et le code du langage sont obligatoires.");
                return;
            }
            for (LanguageInfo language : languages) {
                if (language.code().equalsIgnoreCase(codeText)
                        || language.label().equalsIgnoreCase(labelText)) {
                    event.consume();
                    Alerts.error(dialog.getDialogPane(),
                            "Ce langage existe déjà dans le catalogue.");
                    return;
                }
            }
        });

        dialog.showAndWait().ifPresent(result -> {
            if (result == save && listener != null) {
                listener.onAddLanguage(code.getText().trim(), label.getText().trim());
            }
        });
    }

    private VBox quickActions() {
        VBox card = Ui.card(
                Ui.label("Actions rapides", "title-sm"),
                Ui.secondary("Ajouter un utilisateur", "plus", () -> requestNavigate("Utilisateurs")),
                Ui.secondary("Créer un enseignant", "graduation", () -> requestNavigate("Enseignants")),
                Ui.secondary("Superviser la plateforme", "activity", () -> requestNavigate("Supervision")));
        for (Node child : card.getChildren()) {
            if (child instanceof Button button) {
                button.setMaxWidth(Double.MAX_VALUE);
            }
        }
        return card;
    }

    /* ============================================================== USERS */
    public void showUsers(List<UserAccount> users, List<LanguageInfo> tracks,
                          List<LanguageInfo> languages) {
        TableView<UserAccount> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(52);
        table.setPrefHeight(480);
        table.setPlaceholder(Ui.empty("Aucun utilisateur."));

        TableColumn<UserAccount, String> name = new TableColumn<>("NOM");
        name.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().name()));
        name.setPrefWidth(170);

        TableColumn<UserAccount, String> username = new TableColumn<>("EMAIL");
        username.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().username()));
        username.setPrefWidth(130);

        TableColumn<UserAccount, String> role = new TableColumn<>("RÔLE");
        role.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().role().label()));
        role.setPrefWidth(120);

        TableColumn<UserAccount, String> status = new TableColumn<>("STATUT");
        status.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().status()));
        status.setPrefWidth(100);

        TableColumn<UserAccount, Void> actions = new TableColumn<>("ACTIONS");
        actions.setPrefWidth(100);
        actions.setMinWidth(100);
        actions.setCellFactory(column -> new TableCell<>() {
            private final Button edit = Ui.iconButton("edit", "Modifier",
                    () -> userDialog(item(), tracks, languages));
            private final Button delete = Ui.iconButton("trash", "Supprimer", this::confirmDelete);
            private final HBox box = Ui.hbox(4, edit, delete);

            private UserAccount item() {
                return getTableView().getItems().get(getIndex());
            }

            private void confirmDelete() {
                UserAccount account = item();
                if (account != null && Alerts.confirm(AdminView.this, "Supprimer le compte",
                        "Supprimer le compte « " + account.username() + " » ? "
                                + "Cette action est définitive.")) {
                    if (listener != null) {
                        listener.onDeleteUser(account.username());
                    }
                }
            }

            @Override
            protected void updateItem(Void value, boolean empty) {
                super.updateItem(value, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(name, username, role, status, actions);
        FilteredList<UserAccount> filteredUsers = new FilteredList<>(
                FXCollections.observableArrayList(users), user -> true);
        table.setItems(filteredUsers);

        ComboBox<String> userRoleFilter = new ComboBox<>();
        userRoleFilter.getItems().addAll("Tous les rôles", "Étudiant", "Enseignant", "Administrateur");
        userRoleFilter.setValue("Tous les rôles");
        userRoleFilter.setMaxWidth(Double.MAX_VALUE);
        userRoleFilter.setPrefWidth(180);
        userRoleFilter.getStyleClass().add("field");

        ComboBox<String> userStatusFilter = new ComboBox<>();
        userStatusFilter.getItems().addAll("Tous les statuts", "Actif", "Inactif");
        userStatusFilter.setValue("Tous les statuts");
        userStatusFilter.setMaxWidth(Double.MAX_VALUE);
        userStatusFilter.setPrefWidth(180);
        userStatusFilter.getStyleClass().add("field");

        TextField userSearch = Ui.searchField("Rechercher un nom ou une adresse email…", query -> filteredUsers
                .setPredicate(user -> matchesUserFilter(user, query, userRoleFilter.getValue(), userStatusFilter.getValue())));
        userRoleFilter.valueProperty().addListener((observable, oldValue, newValue) -> filteredUsers
                .setPredicate(user -> matchesUserFilter(user, userSearch.getText(), newValue, userStatusFilter.getValue())));
        userStatusFilter.valueProperty().addListener((observable, oldValue, newValue) -> filteredUsers
                .setPredicate(user -> matchesUserFilter(user, userSearch.getText(), userRoleFilter.getValue(), newValue)));
        filteredUsers.setPredicate(user -> matchesUserFilter(user, userSearch.getText(), userRoleFilter.getValue(), userStatusFilter.getValue()));
        HBox filters = Ui.filterBar(userSearch, userRoleFilter, userStatusFilter);

        Button add = Ui.primary("Ajouter un utilisateur", "plus",
                () -> userDialog(null, tracks, languages));
        VBox page = Ui.page("Utilisateurs",
                "Créez les comptes, attribuez les rôles et gérez les accès.",
                add, filters, table);
        page.setSpacing(16);
        setPage(page);
    }

    private boolean matchesUserFilter(UserAccount user, String query, String role, String status) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        if (!normalizedQuery.isEmpty()) {
            String haystack = (user.name() + " " + user.username() + " "
                    + (user.role() == null ? "" : user.role().label()) + " "
                    + (user.status() == null ? "" : user.status())).toLowerCase();
            if (!haystack.contains(normalizedQuery)) {
                return false;
            }
        }
        if (role != null && !"Tous les rôles".equals(role)) {
            if (user.role() == null || !user.role().label().equalsIgnoreCase(role)) {
                return false;
            }
        }
        if (status != null && !"Tous les statuts".equals(status)) {
            if (user.status() == null || !user.status().equalsIgnoreCase(status)) {
                return false;
            }
        }
        return true;
    }

    private void userDialog(UserAccount existing, List<LanguageInfo> tracks,
                            List<LanguageInfo> languages) {
        boolean editing = existing != null;
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(editing ? "Modifier l'utilisateur" : "Nouvel utilisateur");
        dialog.setHeaderText(editing ? "Modifier « " + existing.username() + " »"
                : "Créer un compte");
        styleDialog(dialog);

        TextField name = new TextField(editing ? existing.name() : "");
        name.setPromptText("Nom complet");
        name.getStyleClass().add("field");

        TextField username = new TextField(editing ? existing.username() : "");
        username.setPromptText("Adresse email");
        username.getStyleClass().add("field");
        username.setDisable(editing);

        PasswordField password = new PasswordField();
        password.setPromptText(editing ? "Laisser vide pour ne pas changer (8 caractères min.)"
                : "8 caractères minimum");
        password.getStyleClass().add("field");

        PasswordField confirm = new PasswordField();
        confirm.setPromptText("Confirmer le mot de passe");
        confirm.getStyleClass().add("field");

        ComboBox<Role> role = new ComboBox<>();
        role.getItems().setAll(Role.values());
        role.setMaxWidth(Double.MAX_VALUE);
        role.setValue(editing ? existing.role() : Role.STUDENT);
        role.setDisable(editing);
        role.getStyleClass().add("field");

        ComboBox<String> status = new ComboBox<>();
        status.getItems().setAll("Actif", "Inactif");
        status.setValue(editing ? existing.status() : "Actif");
        status.setMaxWidth(Double.MAX_VALUE);
        status.getStyleClass().add("field");

        ComboBox<LanguageInfo> track = languageCombo(tracks);
        select(track, editing ? existing.track() : "java");
        track.getStyleClass().add("field");

        VBox languagesBox = Ui.vbox(6);
        List<CheckBox> checks = new ArrayList<>();
        for (LanguageInfo language : languages) {
            CheckBox check = new CheckBox(language.label());
            check.setUserData(language.code());
            if (editing && existing.languages().contains(language.code())) {
                check.setSelected(true);
            }
            checks.add(check);
            languagesBox.getChildren().add(check);
        }

        VBox trackField = Ui.formField("LANGAGE D'APPRENTISSAGE", track);
        VBox statusField = Ui.formField("STATUT", status);
        VBox languagesField = Ui.formField("LANGAGES ENSEIGNÉS", languagesBox);

        trackField.visibleProperty().bind(role.valueProperty().isEqualTo(Role.STUDENT));
        trackField.managedProperty().bind(trackField.visibleProperty());
        statusField.visibleProperty().bind(role.valueProperty().isEqualTo(Role.STUDENT));
        statusField.managedProperty().bind(statusField.visibleProperty());
        languagesField.visibleProperty().bind(role.valueProperty().isEqualTo(Role.TEACHER));
        languagesField.managedProperty().bind(languagesField.visibleProperty());

        if (editing) {
            trackField.visibleProperty().unbind();
            trackField.managedProperty().unbind();
            statusField.visibleProperty().unbind();
            statusField.managedProperty().unbind();
            languagesField.visibleProperty().unbind();
            languagesField.managedProperty().unbind();
            trackField.setVisible(existing.role() == Role.STUDENT);
            statusField.setVisible(existing.role() == Role.STUDENT);
            languagesField.setVisible(existing.role() == Role.TEACHER);
        }

        VBox form = new VBox(12);
        form.getChildren().addAll(
                Ui.formField("NOM COMPLET", name),
                Ui.formField("EMAIL", username));
        if (editing) {
            form.getChildren().add(Ui.optionalFormField("NOUVEAU MOT DE PASSE", password));
        } else {
            form.getChildren().addAll(
                    Ui.formField("MOT DE PASSE", password),
                    Ui.formField("CONFIRMER LE MOT DE PASSE", confirm));
        }
        form.getChildren().addAll(
                Ui.formField("RÔLE", role),
                trackField,
                statusField,
                languagesField);
        form.setPadding(new Insets(12, 4, 4, 4));
        form.setPrefWidth(470);

        dialog.getDialogPane().setContent(Ui.dialogContent(form));
        ButtonType save = new ButtonType(editing ? "Enregistrer" : "Créer",
                ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        Node saveButton = dialog.getDialogPane().lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (!editing) {
                String email = username.getText() == null ? "" : username.getText().trim();
                if (!AppState.isEmail(email)) {
                    event.consume();
                    Alerts.error(dialog.getDialogPane(),
                            "Saisissez une adresse email valide.");
                    return;
                }
            }
            String pass = password.getText() == null ? "" : password.getText();
            if (!editing && pass.isBlank()) {
                event.consume();
                Alerts.error(dialog.getDialogPane(), "Le mot de passe est obligatoire.");
                return;
            }
            if (!pass.isEmpty()) {
                if (pass.length() < 8) {
                    event.consume();
                    Alerts.error(dialog.getDialogPane(),
                            "Le mot de passe doit contenir au moins 8 caractères.");
                    return;
                }
                if (!editing && !pass.equals(confirm.getText())) {
                    event.consume();
                    Alerts.error(dialog.getDialogPane(),
                            "Les deux mots de passe ne correspondent pas.");
                }
            }
        });

        dialog.showAndWait().ifPresent(result -> {
            if (result != save || listener == null) {
                return;
            }
            List<String> selectedLanguages = checks.stream()
                    .filter(CheckBox::isSelected)
                    .map(check -> (String) check.getUserData())
                    .toList();
            LanguageInfo chosenTrack = track.getValue();
            String trackCode = chosenTrack == null ? "java" : chosenTrack.code();

            if (editing) {
                listener.onEditUser(existing.username(), name.getText(), password.getText(),
                        status.getValue(), trackCode, selectedLanguages);
            } else {
                listener.onAddUser(name.getText(), username.getText(), password.getText(),
                        role.getValue(), trackCode, selectedLanguages);
            }
        });
    }

    /* =========================================================== TEACHERS */
    public void showTeachers(List<TeacherAccount> teachers, List<LanguageInfo> languages) {
        TableView<TeacherAccount> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(52);
        table.setPrefHeight(460);
        table.setPlaceholder(Ui.empty("Aucun enseignant pour le moment."));

        TableColumn<TeacherAccount, String> name = new TableColumn<>("NOM");
        name.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().name()));
        name.setPrefWidth(180);

        TableColumn<TeacherAccount, String> username = new TableColumn<>("EMAIL");
        username.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().username()));
        username.setPrefWidth(140);

        TableColumn<TeacherAccount, String> assigned = new TableColumn<>("LANGAGES ENSEIGNÉS");
        assigned.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().languages().stream()
                        .map(ProgrammingLanguages::label)
                        .reduce((a, b) -> a + ", " + b)
                        .orElse("—")));
        assigned.setPrefWidth(340);

        TableColumn<TeacherAccount, Void> actions = new TableColumn<>("ACTIONS");
        actions.setPrefWidth(100);
        actions.setMinWidth(100);
        actions.setCellFactory(column -> new TableCell<>() {
            private final Button edit = Ui.iconButton("edit", "Modifier",
                    () -> teacherDialog(item(), languages));
            private final Button delete = Ui.iconButton("trash", "Supprimer", this::confirmDelete);
            private final HBox box = Ui.hbox(4, edit, delete);

            private TeacherAccount item() {
                return getTableView().getItems().get(getIndex());
            }

            private void confirmDelete() {
                TeacherAccount teacher = item();
                if (teacher != null && Alerts.confirm(AdminView.this, "Supprimer l'enseignant",
                        "Supprimer le compte enseignant « " + teacher.username() + " » ?")) {
                    if (listener != null) {
                        listener.onDeleteTeacher(teacher.username());
                    }
                }
            }

            @Override
            protected void updateItem(Void value, boolean empty) {
                super.updateItem(value, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(name, username, assigned, actions);
        FilteredList<TeacherAccount> filteredTeachers = new FilteredList<>(
                FXCollections.observableArrayList(teachers), teacher -> true);
        table.setItems(filteredTeachers);

        ComboBox<String> teacherLanguageFilter = new ComboBox<>();
        teacherLanguageFilter.getItems().add("Tous les langages");
        teacherLanguageFilter.getItems().addAll(new ArrayList<>(ProgrammingLanguages.all().stream().map(LanguageInfo::label).toList()));
        teacherLanguageFilter.setValue("Tous les langages");
        teacherLanguageFilter.setMaxWidth(Double.MAX_VALUE);
        teacherLanguageFilter.setPrefWidth(180);
        teacherLanguageFilter.getStyleClass().add("field");

        TextField teacherSearch = Ui.searchField("Rechercher un nom ou une adresse email…", query -> filteredTeachers
                .setPredicate(teacher -> matchesTeacherFilter(teacher, query, teacherLanguageFilter.getValue())));
        teacherLanguageFilter.valueProperty().addListener((observable, oldValue, newValue) -> filteredTeachers
                .setPredicate(teacher -> matchesTeacherFilter(teacher, teacherSearch.getText(), newValue)));
        filteredTeachers.setPredicate(teacher -> matchesTeacherFilter(teacher, teacherSearch.getText(), teacherLanguageFilter.getValue()));
        HBox filters = Ui.filterBar(teacherSearch, teacherLanguageFilter);

        Button add = Ui.primary("Créer un enseignant", "plus", () -> teacherDialog(null, languages));
        VBox page = Ui.page("Enseignants",
                "Créez les comptes enseignants et attribuez chaque langage à un seul enseignant.",
                add, filters, table);
        page.setSpacing(16);
        setPage(page);
    }

    private boolean matchesTeacherFilter(TeacherAccount teacher, String query, String language) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        if (!normalizedQuery.isEmpty()) {
            String haystack = (teacher.name() + " " + teacher.username()
                    + " " + String.join(" ", teacher.languages())).toLowerCase();
            if (!haystack.contains(normalizedQuery)) {
                return false;
            }
        }
        if (language != null && !"Tous les langages".equals(language)) {
            boolean assigned = teacher.languages() != null && teacher.languages().stream()
                    .map(ProgrammingLanguages::label)
                    .anyMatch(label -> label != null && label.equalsIgnoreCase(language));
            if (!assigned) {
                return false;
            }
        }
        return true;
    }

    private void teacherDialog(TeacherAccount existing, List<LanguageInfo> languages) {
        boolean editing = existing != null;
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(editing ? "Modifier l'enseignant" : "Nouvel enseignant");
        dialog.setHeaderText(editing ? "Modifier « " + existing.username() + " »"
                : "Créer un enseignant");
        styleDialog(dialog);

        TextField name = new TextField(editing ? existing.name() : "");
        name.setPromptText("Nom complet");
        name.getStyleClass().add("field");

        TextField username = new TextField(editing ? existing.username() : "");
        username.setPromptText("Adresse email");
        username.getStyleClass().add("field");
        username.setDisable(editing);

        PasswordField password = new PasswordField();
        password.setPromptText("8 caractères minimum");
        password.getStyleClass().add("field");

        PasswordField confirm = new PasswordField();
        confirm.setPromptText("Confirmer le mot de passe");
        confirm.getStyleClass().add("field");

        VBox languagesBox = Ui.vbox(6);
        List<CheckBox> checks = new ArrayList<>();
        for (LanguageInfo language : languages) {
            CheckBox check = new CheckBox(language.label());
            check.setUserData(language.code());
            if (editing && existing.languages().contains(language.code())) {
                check.setSelected(true);
            }
            checks.add(check);
            languagesBox.getChildren().add(check);
        }

        VBox form = Ui.vbox(12,
                Ui.formField("NOM COMPLET", name),
                Ui.formField("EMAIL", username));
        if (!editing) {
            form.getChildren().addAll(
                    Ui.formField("MOT DE PASSE", password),
                    Ui.formField("CONFIRMER LE MOT DE PASSE", confirm),
                    Ui.banner("Le compte démarre sans cours, exercice ni test : "
                            + "l'enseignant créera son propre contenu.", true));
        }
        form.getChildren().addAll(
                Ui.banner("Chaque langage ne peut être attribué qu'à un seul enseignant.", true),
                Ui.formField("LANGAGES ENSEIGNÉS", languagesBox));
        form.setPadding(new Insets(12, 4, 4, 4));
        form.setPrefWidth(440);

        dialog.getDialogPane().setContent(Ui.dialogContent(form));
        ButtonType save = new ButtonType(editing ? "Enregistrer" : "Créer",
                ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        Node saveButton = dialog.getDialogPane().lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (!editing) {
                String email = username.getText() == null ? "" : username.getText().trim();
                if (!AppState.isEmail(email)) {
                    event.consume();
                    Alerts.error(dialog.getDialogPane(),
                            "Saisissez une adresse email valide.");
                    return;
                }
            }
            String pass = password.getText() == null ? "" : password.getText();
            if (!editing && pass.isBlank()) {
                event.consume();
                Alerts.error(dialog.getDialogPane(), "Le mot de passe est obligatoire.");
                return;
            }
            if (!pass.isEmpty()) {
                if (pass.length() < 8) {
                    event.consume();
                    Alerts.error(dialog.getDialogPane(),
                            "Le mot de passe doit contenir au moins 8 caractères.");
                    return;
                }
                if (!editing && !pass.equals(confirm.getText())) {
                    event.consume();
                    Alerts.error(dialog.getDialogPane(),
                            "Les deux mots de passe ne correspondent pas.");
                }
            }
        });

        dialog.showAndWait().ifPresent(result -> {
            if (result != save || listener == null) {
                return;
            }
            List<String> selected = checks.stream()
                    .filter(CheckBox::isSelected)
                    .map(check -> (String) check.getUserData())
                    .toList();
            if (editing) {
                listener.onEditTeacher(existing.username(), name.getText(), selected);
            } else {
                listener.onAddTeacher(name.getText(), username.getText(), password.getText(),
                        selected);
            }
        });
    }

    /* ============================================================== ROLES */
    public void showRoles(List<RoleInfo> roles) {
        FlowPane grid = new FlowPane(16, 16);
        grid.setPrefWrapLength(900);
        for (RoleInfo role : roles) {
            Label description = Ui.label(role.description(), "muted");
            description.setWrapText(true);
            VBox card = Ui.vbox(10,
                    Ui.hbox(10,
                            Icons.icon(role.name().startsWith("É") ? "graduation"
                                    : role.name().startsWith("E") ? "book" : "shield",
                                    20, "#4A7C59"),
                            Ui.label(role.name(), "title-md")),
                    description,
                    Ui.grow(),
                    Ui.toneBadge("Rôle", role.tone()));
            card.getStyleClass().add("card");
            card.setPrefWidth(280);
            card.setMinHeight(170);
            grid.getChildren().add(card);
        }

        setPage(Ui.page("Rôles et droits",
                "Une vue d'ensemble des accès accordés à chaque type de compte.",
                null, grid));
    }

    /* ========================================================= SUPERVISION */
    public void showSupervision(List<SystemStatus> statuses, List<LanguageInfo> languages) {
        VBox statusesBox = statusesCard(statuses);
        VBox languagesBox = platformLanguagesCard(languages);
        HBox columns = Ui.hbox(16, statusesBox, languagesBox);
        HBox.setHgrow(statusesBox, Priority.ALWAYS);
        HBox.setHgrow(languagesBox, Priority.ALWAYS);

        Label supervisionNote = Ui.label("Les comptes inactifs ne peuvent pas se connecter. "
                + "Le dernier administrateur ne peut pas être supprimé.", "muted");
        supervisionNote.setWrapText(true);

        VBox note = Ui.card(
                Ui.hbox(10, Icons.icon("shield", 18, "#4A7C59"),
                        Ui.label("Supervision", "title-sm")),
                supervisionNote);

        setPage(Ui.page("Supervision",
                "Surveillez les comptes, les cours et les langages de la plateforme.",
                null, columns, note));
    }

    /* ============================================================= HELPERS */
    private String roleBadge(String role) {
        if (role == null) {
            return "badge-muted";
        }
        if (role.startsWith("É")) {
            return "badge-moss";
        }
        if (role.startsWith("E")) {
            return "badge-prairie";
        }
        return "badge-wheat";
    }

    private String statusBadge(String status) {
        return "Actif".equalsIgnoreCase(status) ? "badge-prairie" : "badge-muted";
    }

    private ComboBox<LanguageInfo> languageCombo(List<LanguageInfo> languages) {
        ComboBox<LanguageInfo> combo = new ComboBox<>();
        combo.getItems().setAll(languages);
        combo.setConverter(new StringConverter<>() {
            @Override
            public String toString(LanguageInfo language) {
                return language == null ? "" : language.label();
            }

            @Override
            public LanguageInfo fromString(String text) {
                return null;
            }
        });
        combo.setMaxWidth(Double.MAX_VALUE);
        return combo;
    }

    private void select(ComboBox<LanguageInfo> combo, String code) {
        for (LanguageInfo item : combo.getItems()) {
            if (item.code().equals(code)) {
                combo.setValue(item);
                return;
            }
        }
        if (!combo.getItems().isEmpty()) {
            combo.setValue(combo.getItems().get(0));
        }
    }

    private void styleDialog(Dialog<?> dialog) {
        if (getScene() != null) {
            dialog.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());
            Window owner = getScene().getWindow();
            if (owner != null) {
                dialog.initOwner(owner);
                dialog.setOnShown(event -> clampDialogToScreen(dialog, owner));
            }
        }
        dialog.setResizable(true);
        dialog.getDialogPane().getStyleClass().add("app-dialog");
    }

    /** Keeps a dialog fully inside the visible screen area. */
    private static void clampDialogToScreen(Dialog<?> dialog, Window owner) {
        List<Screen> screens = Screen.getScreensForRectangle(
                owner.getX(), owner.getY(), owner.getWidth(), owner.getHeight());
        Screen screen = screens.isEmpty() ? Screen.getPrimary() : screens.get(0);
        Rectangle2D bounds = screen.getVisualBounds();
        double maxWidth = Math.max(320, bounds.getWidth() - 48);
        double maxHeight = Math.max(280, bounds.getHeight() - 48);
        dialog.setWidth(Math.min(dialog.getWidth(), maxWidth));
        dialog.setHeight(Math.min(dialog.getHeight(), maxHeight));
    }

    private void requestNavigate(String page) {
        if (listener != null) {
            listener.onNavigate(page);
        }
    }

    private void requestLogout() {
        if (listener != null) {
            listener.onLogout();
        }
    }

    public void showInfo(String message) {
        Alerts.info(this, message);
    }

    public void showError(String message) {
        Alerts.error(this, message);
    }

    private void setPage(Node page) {
        setCenter(Ui.scroll(page));
    }
}
