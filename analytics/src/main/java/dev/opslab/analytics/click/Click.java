package dev.opslab.analytics.click;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "clicks")
public class Click {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 16)
    private String code;

    @Column(name = "clicked_at", nullable = false)
    private Instant clickedAt;

    @Column(nullable = false, length = 32)
    private String browser;

    @Column(nullable = false, length = 16)
    private String device;

    @Column(name = "referrer_host")
    private String referrerHost;

    protected Click() {}

    public Click(String code, Instant clickedAt, String browser, String device, String referrerHost) {
        this.code = code;
        this.clickedAt = clickedAt;
        this.browser = browser;
        this.device = device;
        this.referrerHost = referrerHost;
    }
}
