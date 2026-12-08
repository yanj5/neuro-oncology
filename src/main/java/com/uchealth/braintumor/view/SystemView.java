package com.uchealth.braintumor.view;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.sql.Connection;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cache.CacheManager;

import com.uchealth.braintumor.security.Roles;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "system", layout = MainLayout.class)
@PageTitle("System")
@RolesAllowed(Roles.ADMIN)
@SuppressWarnings("serial")
public class SystemView extends VerticalLayout {

    private final DataSource dataSource;
    private final ObjectProvider<MeterRegistry> registry;
    private final ObjectProvider<CacheManager> caches;

    private final Div cards = new Div();
    private final Span updated = new Span();

    public SystemView(DataSource dataSource,
                      ObjectProvider<MeterRegistry> registry,
                      ObjectProvider<CacheManager> caches) {
        this.dataSource = dataSource;
        this.registry = registry;
        this.caches = caches;

        addClassName("compact");
        setSizeFull();
        cards.addClassName("sys-grid");

        Button refresh = new Button("Refresh", VaadinIcon.REFRESH.create(), e -> refresh());
        refresh.addThemeVariants(ButtonVariant.LUMO_SMALL);
        HorizontalLayout bar = new HorizontalLayout(refresh, updated);
        bar.setAlignItems(Alignment.CENTER);

        add(new H1("System"), bar, cards, new H3("Monitoring endpoints"), links());
        refresh();
    }

    // ---------- live values ----------

    private void refresh() {
        cards.removeAll();

        boolean dbUp = false;
        long dbMs = -1;
        long t0 = System.nanoTime();
        try (Connection c = dataSource.getConnection()) {
            dbUp = c.isValid(2);
            dbMs = (System.nanoTime() - t0) / 1_000_000;
        } catch (Exception ex) {
            dbUp = false;
        }

        MemoryMXBean mem = ManagementFactory.getMemoryMXBean();
        long used = mem.getHeapMemoryUsage().getUsed();
        long max = mem.getHeapMemoryUsage().getMax();
        long uptimeMs = ManagementFactory.getRuntimeMXBean().getUptime();

        cards.add(
            card("Application", dbUp ? "UP" : "DEGRADED", dbUp ? "Database reachable" : "Database not reachable", dbUp),
            card("Database", dbUp ? "Connected" : "Unavailable",
                 dbUp ? "Responded in " + dbMs + " ms" : "Check the SQL Server connection", dbUp),
            card("Uptime", formatDuration(Duration.ofMillis(uptimeMs)),
                 "Started " + java.time.Instant.ofEpochMilli(
                     ManagementFactory.getRuntimeMXBean().getStartTime())
                     .atZone(java.time.ZoneId.systemDefault())
                     .format(DateTimeFormatter.ofPattern("MMM d, HH:mm")), true),
            card("Heap memory", mb(used) + " MB",
                 max > 0 ? "of " + mb(max) + " MB (" + (used * 100 / max) + "%)" : "max not set",
                 max <= 0 || used * 100 / max < 85),
            card("Threads", String.valueOf(ManagementFactory.getThreadMXBean().getThreadCount()),
                 "Peak " + ManagementFactory.getThreadMXBean().getPeakThreadCount(), true),
            card("DB connections", poolText(), "Connection pool (active / max)", true),
            card("Caches", cacheText(), cacheNames(), true),
            card("Runtime", "Java " + Runtime.version().feature(),
                 Runtime.getRuntime().availableProcessors() + " processors", true));

        updated.setText("Updated " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private String poolText() {
        Double active = gauge("hikaricp.connections.active");
        Double idle   = gauge("hikaricp.connections.idle");
        Double mx     = gauge("hikaricp.connections.max");
        if (active == null) return "n/a";
        return (int) Math.round(active) + " active / "
             + (idle == null ? "?" : (int) Math.round(idle)) + " idle (max "
             + (mx == null ? "?" : (int) Math.round(mx)) + ")";
    }

    private Double gauge(String name) {
        MeterRegistry r = registry.getIfAvailable();
        if (r == null) return null;
        Gauge g = r.find(name).gauge();
        return g == null ? null : g.value();
    }

    private String cacheText() {
        CacheManager cm = caches.getIfAvailable();
        if (cm == null || cm.getCacheNames().isEmpty()) return "none yet";
        List<String> names = new ArrayList<>(cm.getCacheNames());
        return names.size() + (names.size() == 1 ? " cache" : " caches");
    }
    
    private String cacheNames() {
        CacheManager cm = caches.getIfAvailable();
        if (cm == null || cm.getCacheNames().isEmpty()) return "Created on first use";
        return cm.getCacheNames().stream().sorted().collect(java.util.stream.Collectors.joining(", "));
    }

    private static long mb(long bytes) {
        return bytes / (1024 * 1024);
    }

    private static String formatDuration(Duration d) {
        long days = d.toDays();
        long h = d.toHoursPart();
        long m = d.toMinutesPart();
        return days > 0 ? days + "d " + h + "h" : h > 0 ? h + "h " + m + "m" : m + "m";
    }

    private static Div card(String title, String value, String note, boolean ok) {
        Div t = new Div(title);
        t.addClassName("sys-title");
        Div v = new Div(value);
        v.addClassName("sys-value");
        if (!ok) v.addClassName("sys-bad");
        Div n = new Div(note);
        n.addClassName("sys-note");
        Div box = new Div(t, v, n);
        box.addClassName("sys-card");
        return box;
    }

    // ---------- links ----------

    private Div links() {
        Div box = new Div(
            link("Health", "/actuator/health", "Up/down status, with details for admins"),
            link("Metrics", "/actuator/metrics", "JVM, HTTP, connection pool metric names"),
            link("Request timings", "/actuator/metrics/http.server.requests", "Counts and latency of requests"),
            link("Caches", "/actuator/caches", "Registered caches and manager"),
            link("Loggers", "/actuator/loggers", "View log levels"),
            link("Thread dump", "/actuator/threaddump", "Diagnose slowness or hangs"));
        box.addClassName("sys-grid");
        return box;
    }

    private static Div link(String title, String href, String text) {
        Anchor a = new Anchor(href, title);
        a.setTarget("_blank");
        a.getElement().setAttribute("router-ignore", true);
        a.addClassName("sys-title");
        Div n = new Div(text);
        n.addClassName("sys-note");
        Div box = new Div(a, n);
        box.addClassName("sys-card");
        return box;
    }
}