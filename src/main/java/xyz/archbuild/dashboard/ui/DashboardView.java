package xyz.archbuild.dashboard.ui;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import xyz.archbuild.base.ui.ViewToolbar;
import xyz.archbuild.dashboard.DashboardService;
import xyz.archbuild.dashboard.DashboardService.MembroStatusPagamento;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Route("")
@PageTitle("Dashboard")
@Menu(order = 0, icon = "vaadin:chart", title = "Dashboard")
class DashboardView extends VerticalLayout {

    DashboardView(DashboardService dashboardService) {
        var anoCorrente = java.time.Year.now().getValue();
        var inicio = YearMonth.of(anoCorrente, 1);
        var fim = YearMonth.of(anoCorrente, 12);

        var dados = dashboardService.listarMembrosComStatusPagamento(inicio, fim);

        var grid = new Grid<MembroStatusPagamento>();
        grid.setItems(dados);
        grid.addColumn(d -> d.membro().getNome()).setHeader("Membro").setFlexGrow(1);

        var dateFormatter = DateTimeFormatter.ofPattern("MMM/yy", Locale.forLanguageTag("pt-BR"));
        var hoje = YearMonth.now();
        for (var m = 1; m <= 12; m++) {
            final var mes = YearMonth.of(anoCorrente, m);
            grid.addComponentColumn(d -> {
                var icon = VaadinIcon.CIRCLE.create();
                String cor;
                if (mes.isAfter(hoje)) {
                    cor = "var(--lumo-contrast-50pct)";
                } else {
                    var pagou = d.statusPorMes().getOrDefault(mes, false);
                    icon = pagou ? VaadinIcon.CHECK_CIRCLE.create() : VaadinIcon.CLOSE_CIRCLE.create();
                    if (mes.equals(hoje)) {
                        cor = pagou ? "var(--lumo-success-color)" : "var(--lumo-warning-color)";
                    } else {
                        cor = pagou ? "var(--lumo-success-color)" : "var(--lumo-error-color)";
                    }
                }
                icon.setColor(cor);
                icon.setSize("24px");
                return icon;
            }).setHeader(mes.format(dateFormatter)).setFlexGrow(0).setWidth("80px");
        }

        grid.setEmptyStateText("Nenhum membro cadastrado");
        grid.setSizeFull();
        grid.addThemeVariants(GridVariant.LUMO_NO_BORDER);

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getStyle().setOverflow(Style.Overflow.HIDDEN);

        add(new ViewToolbar("Dashboard " + anoCorrente + " - Status de Pagamento"));
        add(grid);
    }
}
