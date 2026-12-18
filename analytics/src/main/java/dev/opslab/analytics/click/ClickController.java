package dev.opslab.analytics.click;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** HTTP layer only. All logic lives in ClickService. */
@RestController
@RequestMapping("/api")
public class ClickController {

    private final ClickService service;

    public ClickController(ClickService service) {
        this.service = service;
    }

    // SECURITY NOTE: anyone who can reach this endpoint can add fake clicks.
    // In step 4 a Kubernetes NetworkPolicy will allow only the shortener to call it.
    @PostMapping("/clicks")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void record(@Valid @RequestBody ClickEvent event) {
        service.record(event);
    }

    @GetMapping("/stats")
    public Stats stats(@RequestParam(defaultValue = "7") int days) {
        return service.stats(days);
    }
}
