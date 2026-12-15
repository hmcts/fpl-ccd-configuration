package uk.gov.hmcts.reform.fpl.controllers.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.OverrideAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.gov.hmcts.reform.ccd.client.model.CaseDetails;
import uk.gov.hmcts.reform.fpl.controllers.AbstractCallbackTest;
import uk.gov.hmcts.reform.fpl.model.CaseData;
import uk.gov.hmcts.reform.fpl.service.OrganisationService;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@WebMvcTest(MigrateCaseController.class)
@OverrideAutoConfiguration(enabled = true)
class MigrateCaseControllerTest extends AbstractCallbackTest {

    MigrateCaseControllerTest() {
        super("migrate-case");
    }

    private static final String INVALID_MIGRATION_ID = "invalid id";
    private static final String REMOVE_MIGRATION_ID = "DFPL-3465-remove";
    private static final String RESTORE_MIGRATION_ID = "DFPL-3465-restore";
    private static final long EXPECTED_CASE_ID = 1787836802184113L;
    private static final String ORGANISATION_ID = "HCKAR6U";
    private static final String CASE_ROLE = "[SOLICITORA]";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper mapper;
    @MockBean
    private OrganisationService organisationService;

    @Test
    void shouldThrowExceptionWhenMigrationNotMappedForMigrationID() {
        CaseData caseData = CaseData.builder().build();

        assertThatThrownBy(() -> postAboutToSubmitEvent(buildCaseDetails(caseData, INVALID_MIGRATION_ID)))
            .getRootCause()
            .isInstanceOf(NoSuchElementException.class)
            .hasMessage("No migration mapped to " + INVALID_MIGRATION_ID);
    }


    @Test
    void shouldRemoveRespondentPolicy() {
        CaseData caseData = CaseData.builder()
            .id(EXPECTED_CASE_ID)
            .build();

        CaseDetails caseDetails = buildCaseDetails(caseData, REMOVE_MIGRATION_ID);

        caseDetails.getData().put("respondentPolicy0", Map.of(
            "Organisation", Map.of(
                "OrganisationID", ORGANISATION_ID
            ),
            "OrgPolicyCaseAssignedRole", CASE_ROLE
        ));

        var response = postAboutToSubmitEvent(caseDetails);

        JsonNode policy = mapper.valueToTree(
            response.getData().get("respondentPolicy0"));

        assertThat(policy.path("Organisation").isObject()).isTrue();
        assertThat(policy.path("Organisation").isEmpty()).isTrue();
        assertThat(policy.path("OrgPolicyCaseAssignedRole").asText())
            .isEqualTo(CASE_ROLE);

        assertThat(response.getData()).doesNotContainKey("migrationId");
    }


    @Test
    void shouldRestoreRespondentPolicy() {
        when(organisationService.findOrganisation(ORGANISATION_ID))
            .thenReturn(Optional.of(
                uk.gov.hmcts.reform.rd.model.Organisation.builder()
                    .name("Test Solicitors")
                    .build()));

        CaseData caseData = CaseData.builder()
            .id(EXPECTED_CASE_ID)
            .build();

        CaseDetails caseDetails = buildCaseDetails(caseData, RESTORE_MIGRATION_ID);

        caseDetails.getData().put("respondentPolicy0", Map.of(
            "Organisation", Map.of(),
            "OrgPolicyCaseAssignedRole", CASE_ROLE
        ));

        var response = postAboutToSubmitEvent(caseDetails);

        JsonNode policy = mapper.valueToTree(
            response.getData().get("respondentPolicy0"));

        assertThat(policy.path("Organisation").path("OrganisationID").asText())
            .isEqualTo(ORGANISATION_ID);

        assertThat(policy.path("OrgPolicyCaseAssignedRole").asText())
            .isEqualTo(CASE_ROLE);

        assertThat(response.getData()).doesNotContainKey("migrationId");
    }


    private CaseDetails buildCaseDetails(CaseData caseData, String migrationId) {
        CaseDetails caseDetails = asCaseDetails(caseData);
        caseDetails.getData().put("migrationId", migrationId);
        return caseDetails;
    }

    @BeforeEach
    void setup() {
        givenSystemUser();
        givenFplService();
    }
}
