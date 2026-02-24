package xyz.archbuild.configuracao.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import xyz.archbuild.base.ui.ViewToolbar;
import xyz.archbuild.configuracao.ConfiguracaoService;

import java.math.BigDecimal;

@Route("configuracao")
@PageTitle("Configuração")
@Menu(order = 5, icon = "vaadin:cog", title = "Configuração")
class ConfiguracaoView extends VerticalLayout {

    ConfiguracaoView(ConfiguracaoService configuracaoService) {
        var valorField = new BigDecimalField("Valor da mensalidade (R$)");
        valorField.setValue(configuracaoService.getValorMensalidade());
        valorField.setWidth("200px");

        var salvarBtn = new Button("Salvar", e -> {
            try {
                configuracaoService.setValorMensalidade(valorField.getValue());
                Notification.show("Valor da mensalidade atualizado", 3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (IllegalArgumentException ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        salvarBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        var form = new FormLayout(valorField);
        form.setWidth("300px");

        setPadding(true);
        add(new ViewToolbar("Configuração"));
        add(form, salvarBtn);
    }
}
