package uk.gov.hmcts.reform.fpl.controllers.support;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.gov.hmcts.reform.ccd.client.model.AboutToStartOrSubmitCallbackResponse;
import uk.gov.hmcts.reform.ccd.client.model.CallbackRequest;
import uk.gov.hmcts.reform.ccd.client.model.CaseDetails;
import uk.gov.hmcts.reform.fpl.controllers.CallbackController;
import uk.gov.hmcts.reform.fpl.enums.CaseRole;
import uk.gov.hmcts.reform.fpl.model.CaseData;
import uk.gov.hmcts.reform.fpl.service.CaseAccessService;
import uk.gov.hmcts.reform.fpl.service.MigrateCaseService;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Consumer;

@Slf4j
@RestController
@RequestMapping("/callback/migrate-case")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class MigrateCaseController extends CallbackController {
    public static final String MIGRATION_ID_KEY = "migrationId";
    private final MigrateCaseService migrateCaseService;
    private final CaseAccessService caseAccessService;

    private final Map<String, Consumer<CaseDetails>> migrations = Map.of(
        "DFPL-log", this::runLog,
        "DFPL-3401", this::run3401,
        "DFPL-3445", this::run3445,
        "DFPL-3465-remove", this::run3465Remove,
        "DFPL-3465-restore", this::run3465Restore
    );

    @PostMapping("/about-to-submit")
    public AboutToStartOrSubmitCallbackResponse handleAboutToSubmit(@RequestBody CallbackRequest callbackRequest) {
        CaseDetails caseDetails = callbackRequest.getCaseDetails();
        String migrationId = (String) caseDetails.getData().get(MIGRATION_ID_KEY);
        Long id = caseDetails.getId();

        log.info("Migration {id = {}, case reference = {}} started", migrationId, id);

        if (!migrations.containsKey(migrationId)) {
            throw new NoSuchElementException("No migration mapped to " + migrationId);
        }

        migrations.get(migrationId).accept(caseDetails);

        log.info("Migration {id = {}, case reference = {}} finished", migrationId, id);

        caseDetails.getData().remove(MIGRATION_ID_KEY);
        return respond(caseDetails);
    }

    private void runLog(CaseDetails caseDetails) {
        log.info("Logging migration on case {}", caseDetails.getId());
    }

    private void run3401(CaseDetails caseDetails) {
        final String migrationId = "DFPL-3401";
        final long expectedCaseId = 1769535489419568L;

        migrateCaseService.doCaseIdCheck(caseDetails.getId(), expectedCaseId, migrationId);

        final CaseData caseData = getCaseData(caseDetails);
        caseDetails.getData().putAll(migrateCaseService.removeCaseNotes(
            caseData,
            migrationId,
            UUID.fromString("7a619586-1829-4044-ab67-ac8c02faac33")
        ));
    }

    private void run3445(CaseDetails caseDetails) {
        final String migrationId = "DFPL-3445";
        final long expectedCaseId = 1791895679036198L;

        migrateCaseService.doCaseIdCheck(caseDetails.getId(), expectedCaseId, migrationId);

        final CaseData caseData = getCaseData(caseDetails);
        caseDetails.getData().putAll(migrateCaseService.updateOutsourcingPolicy(caseData,
            "CPYYWBZ", "EPSMANAGING"));
    }


    private void run3465Remove(CaseDetails caseDetails) {
        final String migrationId = "DFPL-3465-remove";
        final long expectedCaseId = 1787836802184113L;

        migrateCaseService.doCaseIdCheck(caseDetails.getId(), expectedCaseId, migrationId);

        final CaseData caseData = getCaseData(caseDetails);

        caseDetails.getData().putAll(migrateCaseService.resetRespondentPolicy(
            caseData,
            "HCKAR6U",
            CaseRole.SOLICITORA.formattedName(),
            0
        ));
    }


    private void run3465Restore(CaseDetails caseDetails) {
        final String migrationId = "DFPL-3465-restore";
        final long expectedCaseId = 1787836802184113L;

        migrateCaseService.doCaseIdCheck(caseDetails.getId(), expectedCaseId, migrationId);

        final CaseData caseData = getCaseData(caseDetails);

        caseDetails.getData().putAll(migrateCaseService.restoreRespondentPolicy(
            caseData,
            "HCKAR6U",
            CaseRole.SOLICITORA.formattedName(),
            0
        ));
    }



}

