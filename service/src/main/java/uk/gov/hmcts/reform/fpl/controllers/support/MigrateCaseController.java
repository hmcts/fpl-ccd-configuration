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
import uk.gov.hmcts.reform.fpl.model.Address;
import uk.gov.hmcts.reform.fpl.model.CaseData;
import uk.gov.hmcts.reform.fpl.service.MigrateCaseService;

import java.util.List;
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

    private final Map<String, Consumer<CaseDetails>> migrations = Map.of(
        "DFPL-log", this::runLog,
        "DFPL-3446", this::run3446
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

    private void run3446(CaseDetails caseDetails) {
        final String migrationId = "DFPL-3446";
        final long expectedCaseId = 1786344359333937L;

        final String newOrgName = "Reading Borough Council";
        final String newOrgId = "R3RPZ2J";
        final String orgName = "Wokingham Borough Council";
        final String orgId = "MN0TEYI";
        final String solicitorPhone = "0118 937 3787";
        final String partyFirstName = "Reading Borough Council";
        final Address partyAddress = Address.builder()
            .addressLine1("Civic Offices")
            .addressLine2("19 Bridge Street")
            .addressLine3("Saffron Central Square")
            .postTown("Reading")
            .postcode("RG1 2LU").build();
        final List<UUID> bundleIds = List.of(UUID.fromString("03b95606-2385-4be4-a223-0e16b5dd6bb9"),
            UUID.fromString("a06d0125-b074-4189-8414-5f9e6d7f0d43"));

        migrateCaseService.doCaseIdCheck(caseDetails.getId(), expectedCaseId, migrationId);

        final CaseData caseData = getCaseData(caseDetails);

        caseDetails.getData().putAll(migrateCaseService.updateCaseLocalAuthority(newOrgName,
            "RCC"));
        caseDetails.getData().putAll(migrateCaseService.updateRespondents1(caseData, newOrgName, newOrgId, orgName,
            orgId, solicitorPhone, partyFirstName, partyAddress));
        caseDetails.getData().putAll(migrateCaseService.updateRespondentPolicy(caseData,
            newOrgId, CaseRole.SOLICITORA.formattedName(), 0));
        caseDetails.getData().putAll(migrateCaseService.updateRespondentLAName(caseData, newOrgName));
        caseDetails.getData().putAll(migrateCaseService.updateRespondentLAAddress(caseData, partyAddress));
        caseDetails.getData().putAll(migrateCaseService.updateRespondentLAPhoneNumber(caseData, solicitorPhone));
        caseDetails.getData().putAll(migrateCaseService.updateRespondentLAOrg(caseData, newOrgName, newOrgId));
        caseDetails.getData().putAll(migrateCaseService.updateAdditionalApplications(caseData, bundleIds, newOrgName,
            newOrgId, partyAddress, partyFirstName, orgName, orgId, solicitorPhone));
    }
}

