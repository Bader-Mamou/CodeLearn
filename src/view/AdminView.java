package view;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import javafx.util.StringConverter;
import model.AdminSummary;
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
        VBox statuses = statusesCard(summary.statuses());
        HBox top = Ui.hbox(16, users, statuses);
        HBox.setHgrow(users, Priority.ALWAYS);
        statuses.setMinWidth(300);
        statuses.setPrefWidth(320);

        VBox languages = languagesCard(summary.languages());
        VBox quick = quickActions();
        HBox bottom = Ui.hbox(16, languages, quick);
        HBox.setHgrow(languages, Priority.ALWAYS);
        quick.setMinWidth(300);
        quick.setPrefWidth(320);

        VBox page = Ui.page(null, null, null, header, hero, stats, top, bottom);
        page.setSpacing(18);
        page.setPadding(new Insets(0, 34, 34, 34));
        setPage(page);
    }

    private HBox identity(String name, String role) {
        String initials = initials(name);
        Label initial = Ui.label(initials, "title-sm");
        initial.setStyle("-fx-text-fill: -paper; -fx-font-weight: bold;");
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
        users.setGraphic(Icons.icon("users", 15, "#2C2420"));
        users.setOnAction(e -> requestNavigate("Utilisateurs"));

        Button teachers = Ui.button("Voir les enseignants");
        teachers.setStyle("-fx-background-color: rgba(252,250,245,0.16); -fx-text-fill: -paper;");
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

    private VBox languagesCard(List<LanguageInfo> languages) {
        VBox card = Ui.card(
                Ui.hbox(10, Icons.icon("layers", 17, "#4A7C59"),
                        Ui.label("Langages enseignés", "title-sm")),
                Ui.divider());
        if (languages.isEmpty()) {
            card.getChildren().add(Ui.empty("Aucun langage n'est enseigné pour le moment."));
        }
        for (LanguageInfo language : languages) {
            card.getChildren().add(Ui.hbox(10,
                    Ui.toneDot(Tone.GREEN),
                    Ui.label(language.label(), "body"),
                    Ui.grow(),
                    Ui.badge("Disponible", "badge-prairie")));
        }
        return card;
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

        TableColumn<UserAccount, String> username = new TableColumn<>("IDENTIFIANT");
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
        table.getItems().setAll(users);

        Button add = Ui.primary("Ajouter un utilisateur", "plus",
                () -> userDialog(null, tracks, languages));
        VBox page = Ui.page("Utilisateurs",
                "Créez les comptes, attribuez les rôles et gérez les accès.",
                add, table);
        page.setSpacing(16);
        setPage(page);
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
        username.setPromptText("Identifiant");
        username.getStyleClass().add("field");
        username.setDisable(editing);

        PasswordField password = new PasswordField();
        password.setPromptText(editing ? "Laisser vide pour ne pas changer" : "Mot de passe");
        password.getStyleClass().add("field");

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

        VBox form = Ui.vbox(12,
                Ui.formField("NOM COMPLET", name),
                Ui.formField("IDENTIFIANT", username),
                Ui.formField(editing ? "NOUVEAU MOT DE PASSE" : "MOT DE PASSE", password),
                Ui.formField("RÔLE", role),
                trackField,
                statusField,
                languagesField);
        form.setPadding(new Insets(12, 4, 4, 4));
        form.setPrefWidth(470);

        dialog.getDialogPane().setContent(form);
        ButtonType save = new ButtonType(editing ? "Enregistrer" : "Créer",
                ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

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

        TableColumn<TeacherAccount, String> username = new TableColumn<>("IDENTIFIANT");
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
        table.getItems().setAll(teachers);

        Button add = Ui.primary("Créer un enseignant", "plus", () -> teacherDialog(null, languages));
        VBox page = Ui.page("Enseignants",
                "Créez les comptes enseignants et attribuez leurs langages.",
                add, table);
        page.setSpacing(16);
        setPage(page);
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
        username.setPromptText("Identifiant");
        username.getStyleClass().add("field");
        username.setDisable(editing);

        PasswordField password = new PasswordField();
        password.setPromptText("Mot de passe de connexion");
        password.getStyleClass().add("field");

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
                Ui.formField("IDENTIFIANT", username));
        if (!editing) {
            form.getChildren().addAll(
                    Ui.formField("MOT DE PASSE", password),
                    Ui.banner("Le compte démarre sans cours, exercice ni test : "
                            + "l'enseignant créera son propre contenu.", true));
        }
        form.getChildren().add(Ui.formField("LANGAGES ENSEIGNÉS", languagesBox));
        form.setPadding(new Insets(12, 4, 4, 4));
        form.setPrefWidth(440);

        dialog.getDialogPane().setContent(form);
        ButtonType save = new ButtonType(editing ? "Enregistrer" : "Créer",
                ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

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
    public void showSupervision(List<SystemStatus> statuses) {
        VBox list = Ui.vbox(12);
        for (SystemStatus status : statuses) {
            HBox card = Ui.hbox(14,
                    Ui.toneDot(status.tone()),
                    Ui.vbox(2,
                            Ui.label(status.label(), "title-sm"),
                            Ui.label("État actuel de la plateforme", "muted")),
                    Ui.grow(),
                    Ui.toneBadge(status.status(), status.tone()));
            card.getStyleClass().add("card-flat");
            list.getChildren().add(card);
        }

        Label supervisionNote = Ui.label("Les comptes inactifs ne peuvent pas se connecter. "
                + "Le dernier administrateur ne peut pas être supprimé.", "muted");
        supervisionNote.setWrapText(true);

        VBox note = Ui.card(
                Ui.hbox(10, Icons.icon("shield", 18, "#4A7C59"),
                        Ui.label("Supervision", "title-sm")),
                supervisionNote);

        setPage(Ui.page("Supervision",
                "Surveillez les comptes, les cours et les langages de la plateforme.",
                null, list, note));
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
            dialog.initOwner(getScene().getWindow());
        }
        dialog.getDialogPane().getStyleClass().add("app-dialog");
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
