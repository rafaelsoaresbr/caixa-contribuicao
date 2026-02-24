package xyz.archbuild.membro.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.jspecify.annotations.Nullable;
import xyz.archbuild.base.ui.ViewToolbar;
import xyz.archbuild.membro.FormaPagamento;
import xyz.archbuild.membro.Membro;
import xyz.archbuild.membro.MembroService;
import xyz.archbuild.membro.PagamentoService;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Optional;
import java.util.stream.IntStream;

import static com.vaadin.flow.spring.data.VaadinSpringDataHelpers.toSpringPageRequest;

@Route("membros")
@PageTitle("Membros")
@Menu(order = 1, icon = "vaadin:user", title = "Membros")
class MembroListView extends VerticalLayout {

    private final MembroService membroService;
    private final PagamentoService pagamentoService;
    private final Grid<Membro> membroGrid;

    MembroListView(MembroService membroService, PagamentoService pagamentoService) {
        this.membroService = membroService;
        this.pagamentoService = pagamentoService;

        var novoBtn = new Button("Novo membro", event -> abrirDialogNovo());
        novoBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        var dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(getLocale());

        membroGrid = new Grid<>();
        membroGrid.setItems(query -> membroService.listar(toSpringPageRequest(query)).stream());
        membroGrid.addColumn(Membro::getNome).setHeader("Nome");
        membroGrid.addColumn(m -> Optional.ofNullable(m.getDataNascimento()).map(dateFormatter::format).orElse(""))
                .setHeader("Data de Nascimento");
        membroGrid.addComponentColumn(membro -> {
            var pagarBtn = new Button("Registrar pagamento", e -> abrirDialogPagamento(membro));
            pagarBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            var editarBtn = new Button("Editar", e -> abrirDialogEditar(membro));
            var excluirBtn = new Button("Excluir", e -> confirmarExclusao(membro));
            excluirBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
            var layout = new com.vaadin.flow.component.orderedlayout.HorizontalLayout(pagarBtn, editarBtn, excluirBtn);
            layout.setSpacing(true);
            return layout;
        }).setHeader("Ações").setFlexGrow(0).setWidth("280px");
        membroGrid.setEmptyStateText("Nenhum membro cadastrado");
        membroGrid.setSizeFull();
        membroGrid.addThemeVariants(GridVariant.LUMO_NO_BORDER);

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getStyle().setOverflow(Style.Overflow.HIDDEN);

        add(new ViewToolbar("Membros", ViewToolbar.group(novoBtn)));
        add(membroGrid);
    }

    private void abrirDialogNovo() {
        abrirDialog(null);
    }

    private void abrirDialogEditar(Membro membro) {
        abrirDialog(membro);
    }

    private void abrirDialog(@Nullable Membro membro) {
        var dialog = new Dialog();
        dialog.setHeaderTitle(membro == null ? "Novo membro" : "Editar membro");

        var nomeField = new TextField("Nome");
        nomeField.setRequired(true);
        nomeField.setMaxLength(Membro.NOME_MAX_LENGTH);
        nomeField.setWidthFull();

        var dataNascimentoField = new DatePicker("Data de Nascimento");

        if (membro != null) {
            nomeField.setValue(membro.getNome());
            dataNascimentoField.setValue(membro.getDataNascimento());
        }

        var form = new FormLayout(nomeField, dataNascimentoField);
        form.setWidth("400px");
        dialog.add(form);

        var salvarBtn = new Button("Salvar", e -> {
            try {
                if (membro == null) {
                    membroService.criar(nomeField.getValue(), dataNascimentoField.getValue());
                    Notification.show("Membro cadastrado com sucesso", 3000, Notification.Position.BOTTOM_END)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                } else {
                    membroService.atualizar(membro.getId(), nomeField.getValue(), dataNascimentoField.getValue());
                    Notification.show("Membro atualizado com sucesso", 3000, Notification.Position.BOTTOM_END)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                }
                membroGrid.getDataProvider().refreshAll();
                dialog.close();
            } catch (IllegalArgumentException ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        salvarBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        var cancelarBtn = new Button("Cancelar", e -> dialog.close());

        dialog.getFooter().add(cancelarBtn, salvarBtn);
        dialog.open();
    }

    private void abrirDialogPagamento(Membro membro) {
        var dialog = new Dialog();
        dialog.setHeaderTitle("Registrar pagamento - " + membro.getNome());

        var dataField = new DatePicker("Data do pagamento");
        dataField.setValue(java.time.LocalDate.now());
        dataField.setRequired(true);

        var formaField = new ComboBox<FormaPagamento>("Forma de pagamento");
        formaField.setItems(FormaPagamento.values());
        formaField.setValue(FormaPagamento.PIX);
        formaField.setItemLabelGenerator(f -> f == FormaPagamento.PIX ? "PIX" : "Espécie");

        var mesField = new ComboBox<YearMonth>("Mês de referência");
        var agora = YearMonth.now();
        var meses = IntStream.rangeClosed(0, 23)
                .mapToObj(agora::minusMonths)
                .sorted()
                .toList();
        mesField.setItems(meses);
        mesField.setValue(YearMonth.now());
        mesField.setItemLabelGenerator(ym -> ym.format(DateTimeFormatter.ofPattern("MMM/yyyy", getLocale())));

        var form = new FormLayout(dataField, formaField, mesField);
        form.setWidth("300px");
        dialog.add(form);

        var salvarBtn = new Button("Registrar", e -> {
            try {
                pagamentoService.registrar(membro.getId(), dataField.getValue(), formaField.getValue(), mesField.getValue());
                Notification.show("Pagamento registrado com sucesso", 3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
            } catch (IllegalArgumentException ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        salvarBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        var cancelarBtn = new Button("Cancelar", e -> dialog.close());
        dialog.getFooter().add(cancelarBtn, salvarBtn);
        dialog.open();
    }

    private void confirmarExclusao(Membro membro) {
        var dialog = new ConfirmDialog();
        dialog.setHeader("Excluir membro");
        dialog.setText("Deseja realmente excluir o membro " + membro.getNome() + "?");
        dialog.setConfirmText("Excluir");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            membroService.excluir(membro.getId());
            membroGrid.getDataProvider().refreshAll();
            Notification.show("Membro excluído", 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });
        dialog.open();
    }
}
