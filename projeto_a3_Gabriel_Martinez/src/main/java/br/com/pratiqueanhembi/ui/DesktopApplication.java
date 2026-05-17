package br.com.pratiqueanhembi.ui;

import br.com.pratiqueanhembi.model.*;
import br.com.pratiqueanhembi.repository.*;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Function;

public class DesktopApplication extends Application {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private UsuarioRepository usuarioRepo;
    private ProjetoRepository projetoRepo;
    private EquipeRepository equipeRepo;
    private TarefaRepository tarefaRepo;

    @Override
    public void start(Stage stage) {
        usuarioRepo = new UsuarioRepository();
        projetoRepo = new ProjetoRepository();
        equipeRepo = new EquipeRepository();
        tarefaRepo = new TarefaRepository();

        stage.setTitle("Sistema de Gestao de Projetos e Equipes");

        BorderPane root = new BorderPane();
        root.setTop(buildHeader());

        String dbErro = testarConexao();
        if (dbErro != null) {
            Label aviso = new Label("Banco de dados indisponivel: " + dbErro
                + "\nInicie o MySQL e reinicie o sistema.");
            aviso.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 13;");
            aviso.setWrapText(true);
            VBox painel = new VBox(aviso);
            painel.setPadding(new Insets(30));
            root.setCenter(painel);
        } else {
            root.setCenter(buildTabPane());
        }

        stage.setScene(new Scene(root, 1150, 740));
        stage.show();
    }

    private String testarConexao() {
        try {
            br.com.pratiqueanhembi.db.ConexaoBanco.obter().close();
            return null;
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    // ── Cabecalho ─────────────────────────────────────────────────────────────

    private VBox buildHeader() {
        VBox header = new VBox(4);
        header.setPadding(new Insets(12, 16, 10, 16));
        header.setStyle("-fx-background-color: #1a5276;");

        Label title = new Label("Sistema de Gestao de Projetos e Equipes");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: white;");

        header.getChildren().add(title);
        return header;
    }

    // ── Abas ──────────────────────────────────────────────────────────────────

    private TabPane buildTabPane() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getTabs().addAll(
            new Tab("Usuarios",   buildUsuariosTab()),
            new Tab("Projetos",   buildProjetosTab()),
            new Tab("Equipes",    buildEquipesTab()),
            new Tab("Tarefas",    buildTarefasTab()),
            new Tab("Relatorios", buildRelatoriosTab())
        );
        return tabPane;
    }

    // ── Aba Usuarios ──────────────────────────────────────────────────────────

    private BorderPane buildUsuariosTab() {
        ObservableList<Usuario> data = FXCollections.observableArrayList(usuarioRepo.listar());
        TableView<Usuario> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        addCol(table, "ID",     50,  u -> String.valueOf(u.getId()));
        addCol(table, "Nome",   160, Usuario::getNome);
        addCol(table, "CPF",    110, Usuario::getCpf);
        addCol(table, "Email",  170, Usuario::getEmail);
        addCol(table, "Cargo",  100, Usuario::getCargo);
        addCol(table, "Login",  80,  Usuario::getLogin);
        addCol(table, "Perfil", 100, u -> u.getPerfil().getLabel());

        TextField   tfNome  = new TextField();
        TextField   tfCpf   = new TextField();
        TextField   tfEmail = new TextField();
        TextField   tfCargo = new TextField();
        TextField   tfLogin = new TextField();
        PasswordField tfSenha = new PasswordField();
        ComboBox<PerfilUsuario> cbPerfil = new ComboBox<>(
            FXCollections.observableArrayList(PerfilUsuario.values()));

        long[] editingId = {-1};

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                editingId[0] = sel.getId();
                tfNome.setText(sel.getNome());
                tfCpf.setText(sel.getCpf());
                tfEmail.setText(sel.getEmail());
                tfCargo.setText(sel.getCargo());
                tfLogin.setText(sel.getLogin());
                tfSenha.setText(sel.getSenha());
                cbPerfil.setValue(sel.getPerfil());
            }
        });

        Runnable clearForm = () -> {
            editingId[0] = -1;
            tfNome.clear(); tfCpf.clear(); tfEmail.clear();
            tfCargo.clear(); tfLogin.clear(); tfSenha.clear();
            cbPerfil.setValue(null);
            table.getSelectionModel().clearSelection();
        };

        Button btnNovo = new Button("Novo");
        btnNovo.setOnAction(e -> clearForm.run());

        Button btnSalvar = new Button("Salvar");
        btnSalvar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnSalvar.setOnAction(e -> {
            if (tfNome.getText().isBlank() || tfCpf.getText().isBlank()
                    || tfLogin.getText().isBlank() || cbPerfil.getValue() == null) {
                showError("Preencha os campos obrigatorios: Nome, CPF, Login e Perfil.");
                return;
            }
            try {
                Usuario u = new Usuario();
                u.setNome(tfNome.getText().trim());
                u.setCpf(tfCpf.getText().trim());
                u.setEmail(tfEmail.getText().trim());
                u.setCargo(tfCargo.getText().trim());
                u.setLogin(tfLogin.getText().trim());
                u.setSenha(tfSenha.getText().trim());
                u.setPerfil(cbPerfil.getValue());
                if (editingId[0] == -1) {
                    usuarioRepo.salvar(u);
                } else {
                    u.setId(editingId[0]);
                    usuarioRepo.atualizar(u);
                }
                data.setAll(usuarioRepo.listar());
                clearForm.run();
                showInfo("Usuario salvo com sucesso!");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        Button btnExcluir = new Button("Excluir");
        btnExcluir.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnExcluir.setOnAction(e -> {
            Usuario sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Selecione um usuario."); return; }
            if (confirm("Excluir usuario '" + sel.getNome() + "'?")) {
                try {
                    usuarioRepo.excluir(sel.getId());
                    data.setAll(usuarioRepo.listar());
                    clearForm.run();
                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            }
        });

        GridPane form = formGrid();
        form.addRow(0, lbl("Nome *:"),   tfNome);
        form.addRow(1, lbl("CPF *:"),    tfCpf);
        form.addRow(2, lbl("Email:"),    tfEmail);
        form.addRow(3, lbl("Cargo:"),    tfCargo);
        form.addRow(4, lbl("Login *:"),  tfLogin);
        form.addRow(5, lbl("Senha:"),    tfSenha);
        form.addRow(6, lbl("Perfil *:"), cbPerfil);
        form.add(new HBox(8, btnNovo, btnSalvar, btnExcluir), 1, 7);

        SplitPane split = new SplitPane(table, formBox("Dados do Usuario", form));
        split.setDividerPositions(0.62);
        return new BorderPane(split);
    }

    // ── Aba Projetos ──────────────────────────────────────────────────────────

    private BorderPane buildProjetosTab() {
        ObservableList<Projeto> data = FXCollections.observableArrayList(projetoRepo.listar());
        TableView<Projeto> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        addCol(table, "ID",          50,  p -> String.valueOf(p.getId()));
        addCol(table, "Nome",        160, Projeto::getNome);
        addCol(table, "Inicio",      90,  p -> p.getDataInicio().format(DATE_FMT));
        addCol(table, "Fim Previsto",90,  p -> p.getDataFimPrevista().format(DATE_FMT));
        addCol(table, "Status",      110, p -> p.getStatus().getLabel());
        addCol(table, "Gerente",     140, Projeto::getGerenteNome);

        TextField   tfNome   = new TextField();
        TextArea    taDesc   = new TextArea(); taDesc.setPrefRowCount(2);
        TextField   tfInicio = new TextField(); tfInicio.setPromptText("dd/MM/yyyy");
        TextField   tfFim    = new TextField(); tfFim.setPromptText("dd/MM/yyyy");
        ComboBox<StatusProjeto> cbStatus = new ComboBox<>(
            FXCollections.observableArrayList(StatusProjeto.values()));
        ComboBox<Usuario> cbGerente = new ComboBox<>();
        refreshGerentes(cbGerente);

        long[] editingId = {-1};

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                editingId[0] = sel.getId();
                tfNome.setText(sel.getNome());
                taDesc.setText(sel.getDescricao());
                tfInicio.setText(sel.getDataInicio().format(DATE_FMT));
                tfFim.setText(sel.getDataFimPrevista().format(DATE_FMT));
                cbStatus.setValue(sel.getStatus());
                cbGerente.getItems().stream()
                    .filter(u -> u.getId() == sel.getGerenteId())
                    .findFirst().ifPresent(cbGerente::setValue);
            }
        });

        Runnable clearForm = () -> {
            editingId[0] = -1;
            tfNome.clear(); taDesc.clear(); tfInicio.clear(); tfFim.clear();
            cbStatus.setValue(StatusProjeto.PLANEJADO);
            cbGerente.setValue(null);
            table.getSelectionModel().clearSelection();
        };

        Button btnNovo = new Button("Novo");
        btnNovo.setOnAction(e -> { refreshGerentes(cbGerente); clearForm.run(); });

        Button btnSalvar = new Button("Salvar");
        btnSalvar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnSalvar.setOnAction(e -> {
            if (tfNome.getText().isBlank() || tfInicio.getText().isBlank()
                    || tfFim.getText().isBlank() || cbGerente.getValue() == null) {
                showError("Preencha Nome, Datas e Gerente.");
                return;
            }
            try {
                LocalDate inicio = LocalDate.parse(tfInicio.getText().trim(), DATE_FMT);
                LocalDate fim    = LocalDate.parse(tfFim.getText().trim(), DATE_FMT);
                Projeto p = new Projeto();
                p.setNome(tfNome.getText().trim());
                p.setDescricao(taDesc.getText().trim());
                p.setDataInicio(inicio);
                p.setDataFimPrevista(fim);
                p.setStatus(cbStatus.getValue() != null ? cbStatus.getValue() : StatusProjeto.PLANEJADO);
                p.setGerenteId(cbGerente.getValue().getId());
                if (editingId[0] == -1) {
                    projetoRepo.salvar(p);
                } else {
                    p.setId(editingId[0]);
                    projetoRepo.atualizar(p);
                }
                data.setAll(projetoRepo.listar());
                clearForm.run();
                showInfo("Projeto salvo com sucesso!");
            } catch (DateTimeParseException ex) {
                showError("Data invalida. Use o formato dd/MM/yyyy.");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        Button btnExcluir = new Button("Excluir");
        btnExcluir.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnExcluir.setOnAction(e -> {
            Projeto sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Selecione um projeto."); return; }
            if (confirm("Excluir projeto '" + sel.getNome() + "'?")) {
                try {
                    projetoRepo.excluir(sel.getId());
                    data.setAll(projetoRepo.listar());
                    clearForm.run();
                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            }
        });

        GridPane form = formGrid();
        form.addRow(0, lbl("Nome *:"),        tfNome);
        form.addRow(1, lbl("Descricao:"),     taDesc);
        form.addRow(2, lbl("Inicio *:"),      tfInicio);
        form.addRow(3, lbl("Fim Previsto *:"), tfFim);
        form.addRow(4, lbl("Status:"),        cbStatus);
        form.addRow(5, lbl("Gerente *:"),     cbGerente);
        form.add(new HBox(8, btnNovo, btnSalvar, btnExcluir), 1, 6);

        SplitPane split = new SplitPane(table, formBox("Dados do Projeto", form));
        split.setDividerPositions(0.60);
        return new BorderPane(split);
    }

    // ── Aba Equipes ───────────────────────────────────────────────────────────

    private BorderPane buildEquipesTab() {
        ObservableList<Equipe> data = FXCollections.observableArrayList(equipeRepo.listar());
        TableView<Equipe> tableEquipes = new TableView<>(data);
        tableEquipes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        addCol(tableEquipes, "ID",        60,  e -> String.valueOf(e.getId()));
        addCol(tableEquipes, "Nome",      160, Equipe::getNome);
        addCol(tableEquipes, "Descricao", 250, Equipe::getDescricao);

        // Formulario
        TextField tfNome = new TextField();
        TextArea  taDesc = new TextArea(); taDesc.setPrefRowCount(2);

        // Membros
        ObservableList<Usuario> membrosData = FXCollections.observableArrayList();
        TableView<Usuario> tableMembros = new TableView<>(membrosData);
        tableMembros.setPrefHeight(160);
        tableMembros.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        addCol(tableMembros, "Nome",  130, Usuario::getNome);
        addCol(tableMembros, "Email", 160, Usuario::getEmail);
        addCol(tableMembros, "Perfil", 90, u -> u.getPerfil().getLabel());

        ComboBox<Usuario> cbAddMembro = new ComboBox<>();
        cbAddMembro.setPromptText("Selecionar usuario...");
        cbAddMembro.setPrefWidth(210);
        Button btnAddMembro = new Button("Adicionar");
        Button btnRemMembro = new Button("Remover");

        // Projetos alocados
        ObservableList<Projeto> projetosEquipeData = FXCollections.observableArrayList();
        TableView<Projeto> tableProjEquipe = new TableView<>(projetosEquipeData);
        tableProjEquipe.setPrefHeight(140);
        tableProjEquipe.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        addCol(tableProjEquipe, "Nome",   160, Projeto::getNome);
        addCol(tableProjEquipe, "Status", 100, p -> p.getStatus().getLabel());

        ComboBox<Projeto> cbAddProjeto = new ComboBox<>();
        cbAddProjeto.setPromptText("Selecionar projeto...");
        cbAddProjeto.setPrefWidth(210);
        Button btnAlocar    = new Button("Alocar");
        Button btnDesalocar = new Button("Desalocar");

        long[] editingId = {-1};

        // Listener unico para selecao de equipe
        tableEquipes.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                editingId[0] = sel.getId();
                tfNome.setText(sel.getNome());
                taDesc.setText(sel.getDescricao());
                membrosData.setAll(equipeRepo.buscarMembros(sel.getId()));
                projetosEquipeData.setAll(equipeRepo.buscarProjetos(sel.getId()));
                List<Usuario> todos = usuarioRepo.listar();
                todos.removeIf(u -> membrosData.stream().anyMatch(m -> m.getId() == u.getId()));
                cbAddMembro.setItems(FXCollections.observableArrayList(todos));
                cbAddProjeto.setItems(FXCollections.observableArrayList(projetoRepo.listar()));
            }
        });

        // Membros handlers
        btnAddMembro.setOnAction(e -> {
            long eid = editingId[0];
            if (eid == -1 || cbAddMembro.getValue() == null) return;
            equipeRepo.adicionarMembro(eid, cbAddMembro.getValue().getId());
            membrosData.setAll(equipeRepo.buscarMembros(eid));
            List<Usuario> todos = usuarioRepo.listar();
            todos.removeIf(u -> membrosData.stream().anyMatch(m -> m.getId() == u.getId()));
            cbAddMembro.setItems(FXCollections.observableArrayList(todos));
            cbAddMembro.setValue(null);
        });

        btnRemMembro.setOnAction(e -> {
            long eid = editingId[0];
            if (eid == -1) { showError("Selecione uma equipe."); return; }
            Usuario sel = tableMembros.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Selecione um membro para remover."); return; }
            equipeRepo.removerMembro(eid, sel.getId());
            membrosData.setAll(equipeRepo.buscarMembros(eid));
            List<Usuario> todos = usuarioRepo.listar();
            todos.removeIf(u -> membrosData.stream().anyMatch(m -> m.getId() == u.getId()));
            cbAddMembro.setItems(FXCollections.observableArrayList(todos));
        });

        // Alocacao handlers
        btnAlocar.setOnAction(e -> {
            long eid = editingId[0];
            if (eid == -1 || cbAddProjeto.getValue() == null) return;
            equipeRepo.alocarEmProjeto(eid, cbAddProjeto.getValue().getId());
            projetosEquipeData.setAll(equipeRepo.buscarProjetos(eid));
            cbAddProjeto.setValue(null);
        });

        btnDesalocar.setOnAction(e -> {
            long eid = editingId[0];
            if (eid == -1) { showError("Selecione uma equipe."); return; }
            Projeto sel = tableProjEquipe.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Selecione um projeto para desalocar."); return; }
            equipeRepo.desalocarDeProjeto(eid, sel.getId());
            projetosEquipeData.setAll(equipeRepo.buscarProjetos(eid));
        });

        // CRUD equipe
        Button btnNovo    = new Button("Nova Equipe");
        Button btnSalvar  = new Button("Salvar");
        btnSalvar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        Button btnExcluir = new Button("Excluir");
        btnExcluir.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

        btnNovo.setOnAction(e -> {
            editingId[0] = -1;
            tfNome.clear(); taDesc.clear();
            membrosData.clear(); projetosEquipeData.clear();
            cbAddMembro.setItems(FXCollections.observableArrayList());
            cbAddProjeto.setItems(FXCollections.observableArrayList());
            tableEquipes.getSelectionModel().clearSelection();
        });

        btnSalvar.setOnAction(e -> {
            if (tfNome.getText().isBlank()) { showError("Informe o nome da equipe."); return; }
            try {
                Equipe eq = new Equipe();
                eq.setNome(tfNome.getText().trim());
                eq.setDescricao(taDesc.getText().trim());
                if (editingId[0] == -1) {
                    long newId = equipeRepo.salvar(eq);
                    editingId[0] = newId;
                } else {
                    eq.setId(editingId[0]);
                    equipeRepo.atualizar(eq);
                }
                data.setAll(equipeRepo.listar());
                showInfo("Equipe salva com sucesso!");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        btnExcluir.setOnAction(e -> {
            Equipe sel = tableEquipes.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Selecione uma equipe."); return; }
            if (confirm("Excluir equipe '" + sel.getNome() + "'?")) {
                try {
                    equipeRepo.excluir(sel.getId());
                    data.setAll(equipeRepo.listar());
                    editingId[0] = -1;
                    tfNome.clear(); taDesc.clear();
                    membrosData.clear(); projetosEquipeData.clear();
                    tableEquipes.getSelectionModel().clearSelection();
                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            }
        });

        GridPane formEquipe = formGrid();
        formEquipe.addRow(0, lbl("Nome *:"),    tfNome);
        formEquipe.addRow(1, lbl("Descricao:"), taDesc);
        formEquipe.add(new HBox(8, btnNovo, btnSalvar, btnExcluir), 1, 2);

        HBox membrosBar = new HBox(8, cbAddMembro, btnAddMembro, btnRemMembro);
        membrosBar.setPadding(new Insets(4, 0, 4, 0));

        HBox projetosBar = new HBox(8, cbAddProjeto, btnAlocar, btnDesalocar);
        projetosBar.setPadding(new Insets(4, 0, 4, 0));

        VBox rightPanel = new VBox(8,
            boldLabel("Dados da Equipe"), formEquipe,
            new Separator(),
            boldLabel("Membros"), membrosBar, tableMembros,
            new Separator(),
            boldLabel("Projetos Alocados"), projetosBar, tableProjEquipe
        );
        rightPanel.setPadding(new Insets(10));
        rightPanel.setStyle("-fx-border-color: #bdc3c7;");

        SplitPane split = new SplitPane(tableEquipes, rightPanel);
        split.setDividerPositions(0.40);
        return new BorderPane(split);
    }

    // ── Aba Tarefas ───────────────────────────────────────────────────────────

    private BorderPane buildTarefasTab() {
        ObservableList<Tarefa> data = FXCollections.observableArrayList(tarefaRepo.listar());
        TableView<Tarefa> table = new TableView<>(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        addCol(table, "ID",          50,  t -> String.valueOf(t.getId()));
        addCol(table, "Nome",        150, Tarefa::getNome);
        addCol(table, "Projeto",     130, Tarefa::getProjetoNome);
        addCol(table, "Responsavel", 120, t -> t.getResponsavelNome() != null ? t.getResponsavelNome() : "-");
        addCol(table, "Prazo",       90,  t -> t.getPrazo().format(DATE_FMT));
        addCol(table, "Status",      100, t -> t.getStatus().getLabel());

        ComboBox<Projeto> cbFiltro = new ComboBox<>(
            FXCollections.observableArrayList(projetoRepo.listar()));
        cbFiltro.setPromptText("Filtrar por projeto...");
        cbFiltro.setPrefWidth(250);
        cbFiltro.setOnAction(e -> {
            if (cbFiltro.getValue() != null)
                data.setAll(tarefaRepo.buscarPorProjeto(cbFiltro.getValue().getId()));
        });
        Button btnTodos = new Button("Mostrar Todos");
        btnTodos.setOnAction(e -> { cbFiltro.setValue(null); data.setAll(tarefaRepo.listar()); });
        HBox filterBar = new HBox(8, lbl("Filtro:"), cbFiltro, btnTodos);
        filterBar.setPadding(new Insets(8));

        TextField   tfNome  = new TextField();
        TextArea    taDesc  = new TextArea(); taDesc.setPrefRowCount(2);
        ComboBox<Projeto>      cbProjeto = new ComboBox<>(
            FXCollections.observableArrayList(projetoRepo.listar()));
        ComboBox<Usuario>      cbResp    = new ComboBox<>(
            FXCollections.observableArrayList(usuarioRepo.listar()));
        cbResp.setPromptText("Nenhum (opcional)");
        TextField   tfPrazo = new TextField(); tfPrazo.setPromptText("dd/MM/yyyy");
        ComboBox<StatusTarefa> cbStatus  = new ComboBox<>(
            FXCollections.observableArrayList(StatusTarefa.values()));
        cbStatus.setValue(StatusTarefa.PENDENTE);

        long[] editingId = {-1};

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                editingId[0] = sel.getId();
                tfNome.setText(sel.getNome());
                taDesc.setText(sel.getDescricao());
                cbProjeto.getItems().stream()
                    .filter(p -> p.getId() == sel.getProjetoId())
                    .findFirst().ifPresent(cbProjeto::setValue);
                if (sel.getResponsavelId() != null) {
                    cbResp.getItems().stream()
                        .filter(u -> u.getId() == sel.getResponsavelId())
                        .findFirst().ifPresent(cbResp::setValue);
                } else {
                    cbResp.setValue(null);
                }
                tfPrazo.setText(sel.getPrazo().format(DATE_FMT));
                cbStatus.setValue(sel.getStatus());
            }
        });

        Runnable clearForm = () -> {
            editingId[0] = -1;
            tfNome.clear(); taDesc.clear(); cbProjeto.setValue(null);
            cbResp.setValue(null); tfPrazo.clear();
            cbStatus.setValue(StatusTarefa.PENDENTE);
            table.getSelectionModel().clearSelection();
        };

        Button btnNovo = new Button("Nova Tarefa");
        btnNovo.setOnAction(e -> {
            cbProjeto.setItems(FXCollections.observableArrayList(projetoRepo.listar()));
            cbResp.setItems(FXCollections.observableArrayList(usuarioRepo.listar()));
            clearForm.run();
        });

        Button btnSalvar = new Button("Salvar");
        btnSalvar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnSalvar.setOnAction(e -> {
            if (tfNome.getText().isBlank() || cbProjeto.getValue() == null || tfPrazo.getText().isBlank()) {
                showError("Preencha Nome, Projeto e Prazo.");
                return;
            }
            try {
                LocalDate prazo = LocalDate.parse(tfPrazo.getText().trim(), DATE_FMT);
                Tarefa t = new Tarefa();
                t.setNome(tfNome.getText().trim());
                t.setDescricao(taDesc.getText().trim());
                t.setProjetoId(cbProjeto.getValue().getId());
                t.setResponsavelId(cbResp.getValue() != null ? cbResp.getValue().getId() : null);
                t.setPrazo(prazo);
                t.setStatus(cbStatus.getValue() != null ? cbStatus.getValue() : StatusTarefa.PENDENTE);
                if (editingId[0] == -1) {
                    tarefaRepo.salvar(t);
                } else {
                    t.setId(editingId[0]);
                    tarefaRepo.atualizar(t);
                }
                data.setAll(tarefaRepo.listar());
                clearForm.run();
                showInfo("Tarefa salva com sucesso!");
            } catch (DateTimeParseException ex) {
                showError("Data invalida. Use o formato dd/MM/yyyy.");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        Button btnExcluir = new Button("Excluir");
        btnExcluir.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnExcluir.setOnAction(e -> {
            Tarefa sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Selecione uma tarefa."); return; }
            if (confirm("Excluir tarefa '" + sel.getNome() + "'?")) {
                try {
                    tarefaRepo.excluir(sel.getId());
                    data.setAll(tarefaRepo.listar());
                    clearForm.run();
                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            }
        });

        GridPane form = formGrid();
        form.addRow(0, lbl("Nome *:"),      tfNome);
        form.addRow(1, lbl("Descricao:"),   taDesc);
        form.addRow(2, lbl("Projeto *:"),   cbProjeto);
        form.addRow(3, lbl("Responsavel:"), cbResp);
        form.addRow(4, lbl("Prazo *:"),     tfPrazo);
        form.addRow(5, lbl("Status:"),      cbStatus);
        form.add(new HBox(8, btnNovo, btnSalvar, btnExcluir), 1, 6);

        SplitPane split = new SplitPane(table, formBox("Dados da Tarefa", form));
        split.setDividerPositions(0.60);

        BorderPane tab = new BorderPane(split);
        tab.setTop(filterBar);
        return tab;
    }

    // ── Aba Relatorios ────────────────────────────────────────────────────────

    private ScrollPane buildRelatoriosTab() {
        VBox content = new VBox(16);
        content.setPadding(new Insets(20));

        Label titulo = new Label("Relatorio de Acompanhamento de Projetos");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 16));

        ComboBox<Projeto> cbProjeto = new ComboBox<>(
            FXCollections.observableArrayList(projetoRepo.listar()));
        cbProjeto.setPromptText("Selecione um projeto...");
        cbProjeto.setPrefWidth(300);

        Button btnGerar = new Button("Gerar Relatorio");
        btnGerar.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white;");

        VBox reportArea = new VBox(10);

        btnGerar.setOnAction(e -> {
            if (cbProjeto.getValue() == null) { showError("Selecione um projeto."); return; }
            reportArea.getChildren().clear();
            Projeto p = cbProjeto.getValue();

            GridPane info = new GridPane();
            info.setHgap(16); info.setVgap(6);
            info.addRow(0, boldLabel("Projeto:"),      new Label(p.getNome()));
            info.addRow(1, boldLabel("Descricao:"),    new Label(p.getDescricao() != null ? p.getDescricao() : "-"));
            info.addRow(2, boldLabel("Inicio:"),       new Label(p.getDataInicio().format(DATE_FMT)));
            info.addRow(3, boldLabel("Fim Previsto:"), new Label(p.getDataFimPrevista().format(DATE_FMT)));
            info.addRow(4, boldLabel("Status:"),       new Label(p.getStatus().getLabel()));
            info.addRow(5, boldLabel("Gerente:"),      new Label(p.getGerenteNome()));

            List<Tarefa> tarefas = tarefaRepo.buscarPorProjeto(p.getId());
            long total      = tarefas.size();
            long concluidas = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.CONCLUIDA).count();
            long emAndamento= tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.EM_ANDAMENTO).count();
            long pendentes  = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.PENDENTE).count();
            long atrasadas  = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.ATRASADA).count();

            GridPane resumo = new GridPane();
            resumo.setHgap(16); resumo.setVgap(6);
            resumo.addRow(0, boldLabel("Total de Tarefas:"), new Label(String.valueOf(total)));
            resumo.addRow(1, boldLabel("Concluidas:"),       new Label(String.valueOf(concluidas)));
            resumo.addRow(2, boldLabel("Em Andamento:"),     new Label(String.valueOf(emAndamento)));
            resumo.addRow(3, boldLabel("Pendentes:"),        new Label(String.valueOf(pendentes)));
            resumo.addRow(4, boldLabel("Atrasadas:"),        new Label(String.valueOf(atrasadas)));

            TableView<Tarefa> tblTarefas = new TableView<>(FXCollections.observableArrayList(tarefas));
            tblTarefas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            tblTarefas.setPrefHeight(180);
            addCol(tblTarefas, "Tarefa",      200, Tarefa::getNome);
            addCol(tblTarefas, "Responsavel", 140, t -> t.getResponsavelNome() != null ? t.getResponsavelNome() : "-");
            addCol(tblTarefas, "Prazo",       90,  t -> t.getPrazo().format(DATE_FMT));
            addCol(tblTarefas, "Status",      110, t -> t.getStatus().getLabel());

            List<Equipe> equipes = equipeRepo.buscarPorProjeto(p.getId());
            VBox equipesBox = new VBox(4, boldLabel("Equipes Alocadas:"));
            if (equipes.isEmpty()) {
                equipesBox.getChildren().add(new Label("  Nenhuma equipe alocada."));
            } else {
                for (Equipe eq : equipes)
                    equipesBox.getChildren().add(new Label("  - " + eq.getNome()));
            }

            reportArea.getChildren().addAll(
                new Separator(),
                boldLabel("Informacoes do Projeto"), info,
                new Separator(),
                boldLabel("Resumo de Tarefas"), resumo,
                boldLabel("Lista de Tarefas"), tblTarefas,
                new Separator(),
                equipesBox
            );
        });

        content.getChildren().addAll(
            titulo,
            new HBox(10, lbl("Projeto:"), cbProjeto, btnGerar),
            reportArea
        );

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        return scroll;
    }

    // ── Utilitarios ───────────────────────────────────────────────────────────

    private void refreshGerentes(ComboBox<Usuario> cb) {
        List<Usuario> lista = usuarioRepo.listar().stream()
            .filter(u -> u.getPerfil() == PerfilUsuario.GERENTE
                      || u.getPerfil() == PerfilUsuario.ADMINISTRADOR)
            .toList();
        cb.setItems(FXCollections.observableArrayList(lista));
    }

    private <T> void addCol(TableView<T> table, String title, double width, Function<T, String> fn) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setPrefWidth(width);
        col.setCellValueFactory(c -> new SimpleStringProperty(fn.apply(c.getValue())));
        table.getColumns().add(col);
    }

    private GridPane formGrid() {
        GridPane g = new GridPane();
        g.setPadding(new Insets(12));
        g.setHgap(10);
        g.setVgap(10);
        g.getColumnConstraints().addAll(new ColumnConstraints(120), new ColumnConstraints(230));
        return g;
    }

    private VBox formBox(String titulo, GridPane form) {
        VBox box = new VBox(8, boldLabel(titulo), form);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #bdc3c7;");
        return box;
    }

    private Label lbl(String text) {
        return new Label(text);
    }

    private Label boldLabel(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("System", FontWeight.BOLD, 12));
        return l;
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Erro"); a.setHeaderText(null); a.setContentText(msg);
        a.showAndWait();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Sucesso"); a.setHeaderText(null); a.setContentText(msg);
        a.showAndWait();
    }

    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Confirmacao"); a.setHeaderText(null); a.setContentText(msg);
        return a.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }
}
