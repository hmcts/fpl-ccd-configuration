package uk.gov.hmcts.reform.fpl.controllers.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.OverrideAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import uk.gov.hmcts.reform.ccd.client.model.AboutToStartOrSubmitCallbackResponse;
import uk.gov.hmcts.reform.ccd.client.model.CaseDetails;
import uk.gov.hmcts.reform.fpl.controllers.AbstractCallbackTest;
import uk.gov.hmcts.reform.fpl.model.CaseData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static uk.gov.hmcts.reform.fpl.controllers.support.MigrateCaseController.MIGRATION_ID_KEY;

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

        assertThat(policy.path("Organisation").size()).isEqualTo(1);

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

    @Nested
    class Dfpl3456 {
        private static final String MIGRATION_ID = "DFPL-3456";
        private static final long CASE_ID = 1791667276737134L;
        private static final String FIELD = "qmCaseQueriesCollectionSolicitorA";

        @Test
        void shouldClearSolicitorAQueryCollectionWhenMigrationIdMatches() {
            CaseDetails caseDetails = CaseDetails.builder()
                .id(CASE_ID)
                .data(new HashMap<>(Map.of(
                    MIGRATION_ID_KEY, MIGRATION_ID,
                    FIELD, Map.of(
                        "partyName", "Respondent Solicitor",
                        "caseMessages", List.of(
                            Map.of(
                                "id", "7a619586-1829-4044-ab67-ac8c02faac33",
                                "value", Map.of(
                                    "id", "query-1",
                                    "subject", "Question about evidence",
                                    "body", "Please clarify document timing.",
                                    "name", "Respondent Solicitor",
                                    "createdOn", "2025-06-03T12:00:00.000Z",
                                    "createdBy", "test-user-id"
                                )
                            )
                        )
                    )
                )))
                .build();

            AboutToStartOrSubmitCallbackResponse response = postAboutToSubmitEvent(caseDetails);

            assertThat(response.getData()).doesNotContainKey(MIGRATION_ID_KEY);
            assertThat(response.getData().get(FIELD)).isNull();
        }

        @Test
        void shouldThrowExceptionWhenCaseIdDoesNotMatch() {
            CaseDetails caseDetails = CaseDetails.builder()
                .id(9999999999999999L)
                .data(new HashMap<>(Map.of(MIGRATION_ID_KEY, MIGRATION_ID)))
                .build();

            assertThatThrownBy(() -> postAboutToSubmitEvent(caseDetails))
                .hasRootCauseInstanceOf(AssertionError.class)
                .hasMessageContaining("DFPL-3456");
        }
    }
}
