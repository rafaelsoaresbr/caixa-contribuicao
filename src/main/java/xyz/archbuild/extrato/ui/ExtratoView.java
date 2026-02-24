package xyz.archbuild.extrato.ui;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import xyz.archbuild.base.ui.ViewToolbar;
import xyz.archbuild.extrato.ExtratoService;
import xyz.archbuild.extrato.ExtratoService.ExtratoDTO;
import xyz.archbuild.extrato.ExtratoService.MovimentoDTO;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

@Route("extrato")
@PageTitle("Extrato")
@Menu(order = 4, icon = "vaadin:list", title = "Extrato")
class ExtratoView extends VerticalLayout {

    private final ExtratoService extratoService;
    private final NumberFormat currencyFormat;
    private final ComboBox<YearMonth> mesCombo;
    private final VerticalLayout conteudoLayout;

    ExtratoView(ExtratoService extratoService) {
        this.extratoService = extratoService;
        this.currencyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

        var anoAtual = java.time.Year.now().getValue();
        var meses = IntStream.rangeClosed(anoAtual - 2, anoAtual + 1)
                .boxed()
                .flatMap(ano -> IntStream.rangeClosed(1, 12).mapToObj(m -> YearMonth.of(ano, m)))
                .filter(ym -> !ym.isAfter(YearMonth.now()))
                .sorted((a, b) -> b.compareTo(a))
                .toList();

        mesCombo = new ComboBox<>("Mês/Ano");
        mesCombo.setItems(meses);
        mesCombo.setValue(YearMonth.now());
        mesCombo.setItemLabelGenerator(ym -> ym.format(DateTimeFormatter.ofPattern("MMM/yyyy", Locale.forLanguageTag("pt-BR"))));
        mesCombo.addValueChangeListener(e -> atualizarExtrato());

        conteudoLayout = new VerticalLayout();
        conteudoLayout.setSizeFull();
        conteudoLayout.getStyle().setOverflow(Style.Overflow.HIDDEN);

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getStyle().setOverflow(Style.Overflow.HIDDEN);

        add(new ViewToolbar("Extrato Mensal", ViewToolbar.group(mesCombo)));
        add(conteudoLayout);
        setFlexGrow(1, conteudoLayout);

        atualizarExtrato();
    }

    private void atualizarExtrato() {
        conteudoLayout.removeAll();
        var mes = mesCombo.getValue();
        if (mes == null) return;

        var extrato = extratoService.calcularExtrato(mes);

        var resumoLayout = new VerticalLayout();
        resumoLayout.addClassName("extrato-resumo");
        resumoLayout.setSpacing(true);
        resumoLayout.setWidth("280px");
        resumoLayout.setMinWidth("280px");
        resumoLayout.add(new H3("Resumo"));
        var saldoAntField = new TextField("Saldo anterior");
        saldoAntField.setValue(currencyFormat.format(extrato.saldoAnterior()));
        saldoAntField.setReadOnly(true);
        var entradasField = new TextField("Entradas no mês");
        entradasField.setValue(currencyFormat.format(extrato.entradas()));
        entradasField.setReadOnly(true);
        var saidasField = new TextField("Saídas no mês");
        saidasField.setValue(currencyFormat.format(extrato.saidas()));
        saidasField.setReadOnly(true);
        var saldoFinalField = new TextField("Saldo final");
        saldoFinalField.setValue(currencyFormat.format(extrato.saldoFinal()));
        saldoFinalField.setReadOnly(true);
        resumoLayout.add(saldoAntField, entradasField, saidasField, saldoFinalField);

        var grid = new Grid<MovimentoDTO>();
        grid.setItems(extrato.movimentos());
        grid.addColumn(MovimentoDTO::data).setHeader("Data")
                .setComparator((a, b) -> a.data().compareTo(b.data()));
        grid.addColumn(MovimentoDTO::descricao).setHeader("Descrição");
        grid.addColumn(m -> currencyFormat.format(m.valor())).setHeader("Valor");
        grid.addColumn(m -> m.entrada() ? "Entrada" : "Saída").setHeader("Tipo");
        grid.setEmptyStateText("Nenhum movimento no período");
        grid.setSizeFull();
        grid.addThemeVariants(GridVariant.LUMO_NO_BORDER);

        var painelHorizontal = new HorizontalLayout(resumoLayout, grid);
        painelHorizontal.setSizeFull();
        painelHorizontal.setFlexGrow(1, grid);
        painelHorizontal.setSpacing(true);
        painelHorizontal.setPadding(true);
        painelHorizontal.getStyle().setOverflow(Style.Overflow.HIDDEN);

        conteudoLayout.add(painelHorizontal);
        conteudoLayout.setFlexGrow(1, painelHorizontal);
    }
}
