package org.delcom.demoifs18005springbootcashflow.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.contextmenu.SubMenu;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.RouterLink;
import org.delcom.demoifs18005springbootcashflow.domain.entity.User;
import org.delcom.demoifs18005springbootcashflow.domain.repository.IUserRepository;
import org.delcom.demoifs18005springbootcashflow.framework.auth.AuthSession;

import java.util.Optional;

/**
 * Main application shell with global authentication guard, sidebar navigation, and avatar menu.
 */
public class MainLayout extends AppLayout implements BeforeEnterObserver {

    private final IUserRepository userRepository;
    private final HorizontalLayout userHeaderArea = new HorizontalLayout();
    private final VerticalLayout drawerLinks = new VerticalLayout();

    public MainLayout(IUserRepository userRepository) {
        this.userRepository = userRepository;

        DrawerToggle toggle = new DrawerToggle();
        Span appTitle = new Span("Cashflow");
        appTitle.getStyle()
                .set("margin", "0")
                .set("color", "#2563EB")
                .set("font-size", "1.2rem")
                .set("font-weight", "700");

        HorizontalLayout leftHeader = new HorizontalLayout(toggle, appTitle);
        leftHeader.setAlignItems(FlexComponent.Alignment.CENTER);

        userHeaderArea.setAlignItems(FlexComponent.Alignment.CENTER);
        userHeaderArea.setSpacing(true);

        HorizontalLayout navbar = new HorizontalLayout(leftHeader, userHeaderArea);
        navbar.getElement().setAttribute("role", "banner");
        navbar.setWidthFull();
        navbar.setPadding(true);
        navbar.setAlignItems(FlexComponent.Alignment.CENTER);
        navbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        addToNavbar(navbar);

        drawerLinks.getElement().setAttribute("role", "navigation");
        drawerLinks.getElement().setAttribute("aria-label", "Navigasi Utama");
        drawerLinks.setPadding(true);
        drawerLinks.setSpacing(true);
        addToDrawer(drawerLinks);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        getElement().executeJs(
                "const c = this.shadowRoot && this.shadowRoot.querySelector('[part=\"content\"]');"
                        + "if (c) { c.setAttribute('role', 'main'); }"
        );
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Optional<User> current = AuthSession.currentUser(userRepository);
        if (current.isEmpty()) {
            event.forwardTo(LoginView.class);
            return;
        }
        rebuildChrome(current.get());
    }

    /**
     * Rebuilds sidebar links and header avatar state (for instance after profile photo updates).
     */
    public void refreshChrome() {
        AuthSession.currentUser(userRepository).ifPresent(this::rebuildChrome);
    }

    private void rebuildChrome(User user) {
        drawerLinks.removeAll();
        drawerLinks.add(createNavLink("Catatan Keuangan", FinanceView.class));
        drawerLinks.add(createNavLink("Profil Saya", ProfileView.class));
        if (user.isAdmin()) {
            drawerLinks.add(createNavLink("Daftar Pengguna", UsersView.class));
            drawerLinks.add(createNavLink("Transaksi Pengguna", UserTransactionsView.class));
        }

        userHeaderArea.removeAll();
        Avatar avatar = new Avatar(user.getFullName());
        if (user.getPhotoPath() != null && !user.getPhotoPath().isBlank()) {
            avatar.setImage(user.getPhotoPath());
        }

        Span nameBadge = new Span(user.getFullName() + " (" + user.getRole().name() + ")");
        nameBadge.getStyle().set("font-weight", "600").set("font-size", "0.9rem");

        HorizontalLayout triggerContent = new HorizontalLayout(avatar, nameBadge);
        triggerContent.setAlignItems(FlexComponent.Alignment.CENTER);
        triggerContent.setSpacing(true);

        MenuBar menuBar = new MenuBar();
        menuBar.addThemeVariants(MenuBarVariant.LUMO_TERTIARY);
        MenuItem rootItem = menuBar.addItem(triggerContent);
        SubMenu subMenu = rootItem.getSubMenu();
        subMenu.addItem("Profil", e -> UI.getCurrent().navigate(ProfileView.class));
        subMenu.addItem("Keluar", e -> {
            AuthSession.logout();
            UI.getCurrent().navigate(LoginView.class);
        });

        userHeaderArea.add(menuBar);
    }

    private RouterLink createNavLink(String text, Class<? extends com.vaadin.flow.component.Component> target) {
        RouterLink link = new RouterLink(text, target);
        link.addClassName("nav-link");
        link.getStyle()
                .set("display", "block")
                .set("width", "100%")
                .set("padding", "0.5rem 0.75rem")
                .set("border-radius", "8px")
                .set("font-weight", "500")
                .set("color", "#0F172A")
                .set("text-decoration", "none");
        return link;
    }
}
