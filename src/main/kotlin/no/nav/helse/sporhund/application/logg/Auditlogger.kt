package no.nav.helse.sporhund.application.logg

import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.Metrics
import no.nav.helse.sporhund.domain.Identitetsnummer
import no.nav.helse.sporhund.domain.Saksbehandler
import no.nav.sykepenger.libs.logging.Oppslagslogger

internal object Auditlogger {
    private val oppslagslogger = Oppslagslogger(deviceProduct = "Sporhund", name = "personoppslag")

    private val teller: Counter =
        Counter
            .builder("auditlog_total")
            .description("Teller antall auditlogginnslag")
            .register(Metrics.globalRegistry)

    fun auditlogge(
        saksbehandler: Saksbehandler,
        identitetsnummer: Identitetsnummer,
        meldingOmHvaSomSkjedd: String,
    ) {
        logg(saksbehandler, identitetsnummer.value, meldingOmHvaSomSkjedd)
    }

    fun auditloggeManglendeTilgang(
        saksbehandler: Saksbehandler,
        identitetsnummer: Identitetsnummer,
    ) {
        logg(
            saksbehandler,
            identitetsnummer.value,
            "Saksbehandler har ikke tilgang til personen",
            "flexString1" to "Deny",
            severity = Oppslagslogger.Severity.WARN,
        )
    }

    private fun logg(
        saksbehandler: Saksbehandler,
        duid: String,
        meldingOmHvaSomSkjedd: String,
        vararg ekstra: Pair<String, String>,
        severity: Oppslagslogger.Severity = Oppslagslogger.Severity.INFO,
    ) {
        teller.increment()
        val linje =
            oppslagslogger.logg(
                eventClassId = "audit:access",
                suid = saksbehandler.ident.value,
                duid = duid,
                "msg" to meldingOmHvaSomSkjedd,
                *ekstra,
                severity = severity,
            )
        teamLogs.debug("audit-logget: $linje")
    }
}
