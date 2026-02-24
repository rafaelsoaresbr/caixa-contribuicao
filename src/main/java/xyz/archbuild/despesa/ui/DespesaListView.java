package xyz.archbuild.despesa.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.jspecify.annotations.Nullable;
import xyz.archbuild.base.ui.ViewToolbar;
import xyz.archbuild.despesa.Despesa;
import xyz.archbuild.despesa.DespesaService;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import java.util.Optional;

import static com.vaadin.flow.spring.data.VaadinSpringDataHelpers.toSpringPageRequest;

@Route("despesas")
@PageTitle("Despesas")
@Menu(order = 3, icon = "vaadin:money", title = "Despesas")
class DespesaListView extends VerticalLayout {

    private final DespesaService despesaService;
    private final Grid<Despesa> despesaGrid;
    private final NumberFormat currencyFormat;

    DespesaListView(DespesaService despesaService) {
        this.despesaService = despesaService;
        this.currencyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

        var novoBtn = new Button("Nova despesa", event -> abrirDialogNovo());
        novoBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        var dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(getLocale());

        despesaGrid = new Grid<>();
        despesaGrid.setItems(query -> despesaService.listar(toSpringPageRequest(query)).stream());
        despesaGrid.addColumn(Despesa::getDescricao).setHeader("Descrição");
        despesaGrid.addColumn(d -> dateFormatter.format(d.getData())).setHeader("Data");
        despesaGrid.addColumn(d -> currencyFormat.format(d.getValor())).setHeader("Valor");
        despesaGrid.addComponentColumn(despesa -> {
            var editarBtn = new Button("Editar", e -> abrirDialogEditar(despesa));
            var excluirBtn = new Button("Excluir", e -> confirmarExclusao(despesa));
            excluirBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
            var layout = new com.vaadin.flow.component.orderedlayout.HorizontalLayout(editarBtn, excluirBtn);
            layout.setSpacing(true);
            return layout;
        }).setHeader("Ações").setFlexGrow(0).setWidth("150px");
        despesaGrid.setEmptyStateText("Nenhuma despesa cadastrada");
        despesaGrid.setSizeFull();
        despesaGrid.addThemeVariants(GridVariant.LUMO_NO_BORDER);

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getStyle().setOverflow(Style.Overflow.HIDDEN);

        add(new ViewToolbar("Despesas", ViewToolbar.group(novoBtn)));
        add(despesaGrid);
    }

    private void abrirDialogNovo() {
        abrirDialog(null);
    }

    private void abrirDialogEditar(Despesa despesa) {
        abrirDialog(despesa);
    }

    private void abrirDialog(@Nullable Despesa despesa) {
        var dialog = new Dialog();
        dialog.setHeaderTitle(despesa == null ? "Nova despesa" : "Editar despesa");

        var descricaoField = new TextField("Descrição");
        descricaoField.setRequired(true);
        descricaoField.setMaxLength(Despesa.DESCRICAO_MAX_LENGTH);
        descricaoField.setWidthFull();

        var dataField = new DatePicker("Data");
        dataField.setRequired(true);

        var valorField = new BigDecimalField("Valor (R$)");
        valorField.setRequired(true);

        if (despesa != null) {
            descricaoField.setValue(despesa.getDescricao());
            dataField.setValue(despesa.getData());
            valorField.setValue(despesa.getValor());
        } else {
            dataField.setValue(java.time.LocalDate.now());
        }

        var form = new FormLayout(descricaoField, dataField, valorField);
        form.setWidth("400px");
        dialog.add(form);

        var salvarBtn = new Button("Salvar", e -> {
            try {
                var valor = Optional.ofNullable(valorField.getValue()).orElse(BigDecimal.ZERO);
                if (despesa == null) {
                    despesaService.criar(descricaoField.getValue(), dataField.getValue(), valor);
                    Notification.show("Despesa cadastrada com sucesso", 3000, Notification.Position.BOTTOM_END)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                } else {
                    despesaService.atualizar(despesa.getId(), descricaoField.getValue(), dataField.getValue(), valor);
                    Notification.show("Despesa atualizada com sucesso", 3000, Notification.Position.BOTTOM_END)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                }
                despesaGrid.getDataProvider().refreshAll();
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

    private void confirmarExclusao(Despesa despesa) {
        var dialog = new ConfirmDialog();
        dialog.setHeader("Excluir despesa");
        dialog.setText("Deseja realmente excluir a despesa \"" + despesa.getDescricao() + "\"?");
        dialog.setConfirmText("Excluir");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            despesaService.excluir(despesa.getId());
            despesaGrid.getDataProvider().refreshAll();
            Notification.show("Despesa excluída", 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });
        dialog.open();
    }
}
