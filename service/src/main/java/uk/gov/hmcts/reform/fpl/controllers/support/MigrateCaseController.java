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
        "DFPL-3463", this::run3463,
        "DFPL-3456", this::run3456,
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

    private void run3463(CaseDetails caseDetails) {
        final String migrationId = "DFPL-3463";
        final long expectedCaseId = 1791891026173776L;

        migrateCaseService.doCaseIdCheck(caseDetails.getId(), expectedCaseId, migrationId);

        final CaseData caseData = getCaseData(caseDetails);
        caseDetails.getData().putAll(migrateCaseService.updateOutsourcingPolicy(caseData,
            "CPYYWBZ", CaseRole.EPSMANAGING.formattedName()));
    }

    private void run3456(CaseDetails caseDetails) {
        final String migrationId = "DFPL-3456";
        final long expectedCaseId = 1791667276737134L;

        migrateCaseService.doCaseIdCheck(caseDetails.getId(), expectedCaseId, migrationId);

        caseDetails.getData().put("qmCaseQueriesCollectionSolicitorA", null);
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

