package uk.gov.hmcts.reform.fpl.service;

import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import uk.gov.hmcts.reform.ccd.client.model.CaseDetails;
import uk.gov.hmcts.reform.ccd.model.CaseLocation;
import uk.gov.hmcts.reform.ccd.model.ChangeOrganisationRequest;
import uk.gov.hmcts.reform.ccd.model.Organisation;
import uk.gov.hmcts.reform.ccd.model.OrganisationPolicy;
import uk.gov.hmcts.reform.fpl.enums.CaseExtensionReasonList;
import uk.gov.hmcts.reform.fpl.enums.CaseRole;
import uk.gov.hmcts.reform.fpl.enums.EPOType;
import uk.gov.hmcts.reform.fpl.enums.HearingOrderType;
import uk.gov.hmcts.reform.fpl.enums.HearingType;
import uk.gov.hmcts.reform.fpl.enums.JudgeOrMagistrateTitle;
import uk.gov.hmcts.reform.fpl.enums.OrderType;
import uk.gov.hmcts.reform.fpl.enums.ProceedingStatus;
import uk.gov.hmcts.reform.fpl.enums.State;
import uk.gov.hmcts.reform.fpl.enums.UrgencyTimeFrameType;
import uk.gov.hmcts.reform.fpl.enums.YesNo;
import uk.gov.hmcts.reform.fpl.model.Address;
import uk.gov.hmcts.reform.fpl.model.CaseData;
import uk.gov.hmcts.reform.fpl.model.CaseNote;
import uk.gov.hmcts.reform.fpl.model.CaseSummary;
import uk.gov.hmcts.reform.fpl.model.Child;
import uk.gov.hmcts.reform.fpl.model.ChildParty;
import uk.gov.hmcts.reform.fpl.model.CloseCase;
import uk.gov.hmcts.reform.fpl.model.Colleague;
import uk.gov.hmcts.reform.fpl.model.ConfidentialGeneratedOrders;
import uk.gov.hmcts.reform.fpl.model.Court;
import uk.gov.hmcts.reform.fpl.model.CourtBundle;
import uk.gov.hmcts.reform.fpl.model.Grounds;
import uk.gov.hmcts.reform.fpl.model.Hearing;
import uk.gov.hmcts.reform.fpl.model.HearingBooking;
import uk.gov.hmcts.reform.fpl.model.HearingCourtBundle;
import uk.gov.hmcts.reform.fpl.model.HearingDocuments;
import uk.gov.hmcts.reform.fpl.model.Judge;
import uk.gov.hmcts.reform.fpl.model.LocalAuthority;
import uk.gov.hmcts.reform.fpl.model.ManagedDocument;
import uk.gov.hmcts.reform.fpl.model.Orders;
import uk.gov.hmcts.reform.fpl.model.Other;
import uk.gov.hmcts.reform.fpl.model.Others;
import uk.gov.hmcts.reform.fpl.model.Placement;
import uk.gov.hmcts.reform.fpl.model.PositionStatementChild;
import uk.gov.hmcts.reform.fpl.model.PositionStatementRespondent;
import uk.gov.hmcts.reform.fpl.model.Proceeding;
import uk.gov.hmcts.reform.fpl.model.Recipients;
import uk.gov.hmcts.reform.fpl.model.Respondent;
import uk.gov.hmcts.reform.fpl.model.RespondentLocalAuthority;
import uk.gov.hmcts.reform.fpl.model.RespondentParty;
import uk.gov.hmcts.reform.fpl.model.RespondentPolicyData;
import uk.gov.hmcts.reform.fpl.model.RespondentSolicitor;
import uk.gov.hmcts.reform.fpl.model.ReturnApplication;
import uk.gov.hmcts.reform.fpl.model.SentDocument;
import uk.gov.hmcts.reform.fpl.model.SentDocuments;
import uk.gov.hmcts.reform.fpl.model.SkeletonArgument;
import uk.gov.hmcts.reform.fpl.model.StandardDirectionOrder;
import uk.gov.hmcts.reform.fpl.model.Supplement;
import uk.gov.hmcts.reform.fpl.model.SupportingEvidenceBundle;
import uk.gov.hmcts.reform.fpl.model.common.AdditionalApplicationsBundle;
import uk.gov.hmcts.reform.fpl.model.common.C2DocumentBundle;
import uk.gov.hmcts.reform.fpl.model.common.DocumentBundle;
import uk.gov.hmcts.reform.fpl.model.common.DocumentReference;
import uk.gov.hmcts.reform.fpl.model.common.Element;
import uk.gov.hmcts.reform.fpl.model.common.JudgeAndLegalAdvisor;
import uk.gov.hmcts.reform.fpl.model.common.SubmittedC1WithSupplementBundle;
import uk.gov.hmcts.reform.fpl.model.common.Telephone;
import uk.gov.hmcts.reform.fpl.model.common.dynamic.DynamicList;
import uk.gov.hmcts.reform.fpl.model.common.dynamic.DynamicListElement;
import uk.gov.hmcts.reform.fpl.model.event.PlacementEventData;
import uk.gov.hmcts.reform.fpl.model.judicialmessage.JudicialMessage;
import uk.gov.hmcts.reform.fpl.model.order.DraftOrder;
import uk.gov.hmcts.reform.fpl.model.order.HearingOrder;
import uk.gov.hmcts.reform.fpl.model.order.HearingOrdersBundle;
import uk.gov.hmcts.reform.fpl.model.order.Order;
import uk.gov.hmcts.reform.fpl.model.order.UrgentHearingOrder;
import uk.gov.hmcts.reform.fpl.model.order.generated.GeneratedOrder;
import uk.gov.hmcts.reform.fpl.utils.ElementUtils;
import uk.gov.hmcts.reform.rd.model.JudicialUserProfile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static uk.gov.hmcts.reform.fpl.enums.HearingType.ACCELERATED_DISCHARGE_OF_CARE;
import static uk.gov.hmcts.reform.fpl.enums.HearingType.CASE_MANAGEMENT;
import static uk.gov.hmcts.reform.fpl.enums.HearingType.EMERGENCY_PROTECTION_ORDER;
import static uk.gov.hmcts.reform.fpl.enums.HearingType.FAMILY_DRUG_ALCOHOL_COURT;
import static uk.gov.hmcts.reform.fpl.enums.HearingType.FINAL;
import static uk.gov.hmcts.reform.fpl.enums.HearingType.FURTHER_CASE_MANAGEMENT;
import static uk.gov.hmcts.reform.fpl.enums.HearingType.JUDGMENT_AFTER_HEARING;
import static uk.gov.hmcts.reform.fpl.enums.HearingType.OTHER;
import static uk.gov.hmcts.reform.fpl.enums.YesNo.NO;
import static uk.gov.hmcts.reform.fpl.enums.YesNo.YES;
import static uk.gov.hmcts.reform.fpl.utils.ElementUtils.element;
import static uk.gov.hmcts.reform.fpl.utils.ElementUtils.wrapElementsWithUUIDs;
import static uk.gov.hmcts.reform.fpl.utils.TestDataHelper.testAddress;


@ExtendWith({MockitoExtension.class})
@MockitoSettings(strictness = Strictness.LENIENT)
class MigrateCaseServiceTest {

    private static final String MIGRATION_ID = "test-migration";

    @Mock
    private CourtService courtService;

    @Mock
    private MigrateRelatingLAService migrateRelatingLAService;

    @Mock
    private OrganisationService organisationService;

    @Mock
    private CourtLookUpService courtLookUpService;

    @Mock
    private CaseNoteService caseNoteService;

    @Mock
    private com.fasterxml.jackson.databind.ObjectMapper mapper;

    @InjectMocks
    private MigrateCaseService underTest;

    @Test
    void shouldDoHearingOptionCheck() {
        assertDoesNotThrow(() -> underTest.doHearingOptionCheck(1L, "EDIT_HEARING", "EDIT_HEARING", MIGRATION_ID));
    }

    @Test
    void shouldThrowExceptionIfHearingOptionCheckFails() {
        assertThrows(AssertionError.class, () -> underTest.doHearingOptionCheck(1L, "EDIT_PAST_HEARING",
            "EDIT_HEARING", MIGRATION_ID));
    }

    @Test
    void shouldDoCaseIdCheck() {
        assertDoesNotThrow(() -> underTest.doCaseIdCheck(1L, 1L, MIGRATION_ID));
    }

    @Test
    void shouldThrowExceptionIfCaseIdCheckFails() {
        assertThrows(AssertionError.class, () -> underTest.doCaseIdCheck(1L, 2L, MIGRATION_ID));
    }

    @Test
    void shouldThrowExceptionIfCaseIdListCheckFails() {
        assertThrows(AssertionError.class, () -> underTest.doCaseIdCheckList(1L, List.of(2L, 3L), MIGRATION_ID));
    }

    @Test
    void shouldDoStateCheck() {
        assertDoesNotThrow(() -> underTest.doStateCheck(
            State.CASE_MANAGEMENT.toString(),
            State.CASE_MANAGEMENT.toString(),
            1L,
            MIGRATION_ID));
    }

    @Test
    void shouldThrowExceptionIfStateCheckFails() {
        assertThrows(AssertionError.class, () -> underTest.doStateCheck(
            State.CASE_MANAGEMENT.toString(),
            State.CLOSED.toString(),
            1L,
            MIGRATION_ID
        ));
    }

    @Mock
    private CaseConverter caseConverter;

    @Nested
    class FixIncorrectCaseManagementLocation {

        private final long caseId = 1L;

        @Test
        public void shouldFixIncorrectCaseManagementLocation() {
            CaseDetails caseDetails = CaseDetails.builder().data(Map.of()).build();
            when(caseConverter.convert(caseDetails)).thenReturn(CaseData.builder().id(caseId)
                .court(Court.builder().code("270").build()).build());

            assertThat(underTest.fixIncorrectCaseManagementLocation(caseDetails, MIGRATION_ID))
                .extracting("caseManagementLocation", "court")
                .satisfies(tuple -> {
                    assertThat(tuple.get(0))
                        .isInstanceOf(CaseLocation.class)
                        .hasFieldOrPropertyWithValue("region", "3")
                        .hasFieldOrPropertyWithValue("baseLocation", "195537");

                    // Add assertions for 'court' if needed
                    assertThat(tuple.get(1))
                        .isInstanceOf(Court.class)
                        .hasFieldOrPropertyWithValue("epimmsId", "195537");
                });
        }

        @Test
        public void shouldThrowExceptionIfTargetCourtDoesNotMatch() {
            CaseDetails caseDetails = CaseDetails.builder().data(Map.of()).build();
            when(caseConverter.convert(caseDetails)).thenReturn(CaseData.builder().id(caseId)
                .court(Court.builder().code("999").build()).build());

            assertThatThrownBy(() -> underTest
                .fixIncorrectCaseManagementLocation(caseDetails, MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format(
                    "Migration {id = %s, case reference = %s}, Case data does not contain the target court: 270",
                    MIGRATION_ID, caseId));
        }

        @Test
        public void shouldThrowExceptionIfCaseHavingCorrectCaseManagmentLocation() {
            CaseDetails caseDetails = CaseDetails.builder().data(Map.of("caseManagementLocation",
                Map.of("baseLocation", "195537", "region", "3"))).build();
            when(caseConverter.convert(caseDetails)).thenReturn(CaseData.builder().id(caseId)
                .court(Court.builder().code("270").build()).build());

            assertThatThrownBy(() -> underTest
                .fixIncorrectCaseManagementLocation(caseDetails, MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format(
                    "Migration {id = %s, case reference = %s}, `caseManagementLocation` is correct.",
                    MIGRATION_ID, caseId));
        }
    }

    @Nested
    class UpdateOutsourcingPolicy {

        private final String previousOrgId = "ABCDEFG";
        private final String previousOrgName = "Previous Organisation Name";

        private final String newOrgId = "HIJKLMN";
        private final String newOrgName = "New Organisation Name";

        private final String caseRole = "[SOLICITORA]";

        private final Organisation previousOrganisation = Organisation.builder()
            .organisationID(previousOrgId)
            .organisationName(previousOrgName)
            .build();

        private final Organisation newOrganisation = Organisation.builder()
            .organisationID(newOrgId)
            .organisationName(newOrgName)
            .build();

        @Test
        void updateOutsourcingPolicy() {
            when(organisationService.findOrganisation(newOrgId))
                .thenReturn(Optional.of(uk.gov.hmcts.reform.rd.model.Organisation.builder()
                    .name(newOrgName)
                    .build()));
            CaseData caseData = CaseData.builder()
                .id(1L)
                .outsourcingPolicy(OrganisationPolicy.builder()
                    .organisation(previousOrganisation)
                    .orgPolicyCaseAssignedRole(caseRole)
                    .build())
                .build();

            Map<String, OrganisationPolicy> fields = underTest.updateOutsourcingPolicy(caseData, newOrgId,
                null);
            OrganisationPolicy updatedOrgPolicy = fields.get("outsourcingPolicy");
            assertThat(updatedOrgPolicy).isEqualTo(OrganisationPolicy.builder()
                .organisation(newOrganisation)
                .orgPolicyCaseAssignedRole(caseRole)
                .build());
        }

        @Test
        void updateOutsourcingPolicyToThirdParty() {
            when(organisationService.findOrganisation(newOrgId))
                .thenReturn(Optional.of(uk.gov.hmcts.reform.rd.model.Organisation.builder()
                    .name(newOrgName)
                    .build()));
            CaseData caseData = CaseData.builder()
                .id(1L)
                .build();

            Map<String, OrganisationPolicy> fields = underTest.updateOutsourcingPolicy(caseData, newOrgId,
                CaseRole.EPSMANAGING.formattedName());
            OrganisationPolicy updatedOrgPolicy = fields.get("outsourcingPolicy");
            assertThat(updatedOrgPolicy).isEqualTo(OrganisationPolicy.builder()
                .organisation(newOrganisation)
                .orgPolicyCaseAssignedRole(CaseRole.EPSMANAGING.formattedName())
                .build());
        }

        @Test
        void removeApplicantEmailAndStopNotifyingTheirColleagues() {
            Element<Colleague> colleague1 = element(Colleague.builder().email("colleague1@email.com")
                .notificationRecipient(YES.getValue()).build());
            Element<Colleague> colleague2 = element(Colleague.builder().email("colleague2@email.com")
                .notificationRecipient(YES.getValue()).build());
            Element<Colleague> colleague3 = element(Colleague.builder().email("colleague3@email.com")
                .notificationRecipient(YES.getValue()).build());

            Element<LocalAuthority> localAuthority1 = element(LocalAuthority.builder()
                .email("localAuthority1@email.com")
                .colleagues(List.of(colleague1, colleague2))
                .build());
            Element<LocalAuthority> localAuthority2 = element(LocalAuthority.builder()
                .email("localAuthority2@email.com")
                .colleagues(List.of(colleague3))
                .build());

            Element<LocalAuthority> expectedlocalAuthority1 = element(localAuthority1.getId(),
                localAuthority1.getValue().toBuilder()
                    .email(null)
                    .colleagues(List.of(
                        element(colleague1.getId(),
                            colleague1.getValue().toBuilder().notificationRecipient(YesNo.NO.getValue()).build()),
                        element(colleague2.getId(), colleague2.getValue())))
                    .build());

            Element<LocalAuthority> expectedlocalAuthority2 = element(localAuthority2.getId(),
                localAuthority2.getValue().toBuilder()
                    .colleagues(List.of(element(colleague3.getId(), colleague3.getValue().toBuilder().build())))
                    .build());

            CaseData caseData = CaseData.builder()
                .id(1L)
                .localAuthorities(List.of(localAuthority1, localAuthority2))
                .build();

            Map<String, Object> result = underTest.removeApplicantEmailAndStopNotifyingTheirColleagues(caseData,
                MIGRATION_ID, localAuthority1.getId().toString());

            assertThat(result.get("localAuthorities"))
                .isEqualTo(List.of(expectedlocalAuthority1, expectedlocalAuthority2));
        }

        @Test
        void throwExceptionIfApplicantNotFound() {
            Element<Colleague> colleague1 = element(Colleague.builder().email("colleague1@email.com")
                .notificationRecipient(YES.getValue()).build());
            Element<Colleague> colleague2 = element(Colleague.builder().email("colleague2@email.com")
                .notificationRecipient(YES.getValue()).build());
            Element<Colleague> colleague3 = element(Colleague.builder().email("colleague3@email.com")
                .notificationRecipient(YES.getValue()).build());

            Element<LocalAuthority> localAuthority1 = element(LocalAuthority.builder()
                .email("localAuthority1@email.com")
                .colleagues(List.of(colleague1, colleague2))
                .build());

            CaseData caseData = CaseData.builder()
                .id(1L)
                .localAuthorities(List.of(localAuthority1))
                .build();

            AssertionError actualException = assertThrows(AssertionError.class, () -> {
                underTest.removeApplicantEmailAndStopNotifyingTheirColleagues(caseData,
                    MIGRATION_ID, UUID.randomUUID().toString());
            });
            assertThat(actualException.getMessage()).isEqualTo(format(
                "Migration {id = %s, case reference = %s}, invalid local authorities (applicant)",
                MIGRATION_ID, caseData.getId()));
        }
    }

    @Nested
    class UpdateRespondents {

        private final String newOrgId = "HIJKLMN";
        private final String newOrgName = "New Organisation Name";
        private final String orgId = "ABCDEFG";
        private final String orgName = "Previous Organisation Name";

        private final String caseRole = "[SOLICITORA]";

        private final Telephone phoneNumber = Telephone.builder().telephoneNumber("01234567890").build();
        private final Telephone newPhoneNumber = Telephone.builder().telephoneNumber("09876543210").build();

        private final UUID respondentId = UUID.randomUUID();
        private final UUID unchangedRespondentId = UUID.randomUUID();

        private final Address newAddress = Address.builder()
            .addressLine1("Line 1")
            .addressLine2("Line 2")
            .addressLine3("Line 3")
            .postcode("EC1A 1AA").build();

        private int policyIndex = 0;

        private final Organisation previousOrganisation = Organisation.builder()
            .organisationID("ABCDEFG")
            .organisationName("Previous Organisation Name")
            .build();

        private final Organisation newOrganisation = Organisation.builder()
            .organisationID(newOrgId)
            .organisationName(newOrgName)
            .build();

        private final RespondentSolicitor respondentSolicitor = RespondentSolicitor.builder()
            .firstName("Respondent")
            .lastName("Solicitor")
            .email("solicitor@example.com")
            .organisation(previousOrganisation)
            .telephoneNumber(phoneNumber)
            .regionalOfficeAddress(testAddress())
            .build();

        private final Respondent respondent = Respondent.builder()
            .party(RespondentParty.builder().firstName("First").lastName("Respondent").build())
            .solicitor(respondentSolicitor)
            .legalRepresentation("Yes")
            .usingOtherOrg(YES)
            .build();

        private final Respondent unchangedRespondent = Respondent.builder()
            .party(RespondentParty.builder().firstName("Second").lastName("Respondent").build())
            .solicitor(RespondentSolicitor.builder()
                .organisation(Organisation.builder()
                    .organisationID("OPQRSTU")
                    .organisationName("Other Organisation")
                    .build())
                .build())
            .build();

        private final RespondentLocalAuthority respondentLA = RespondentLocalAuthority.builder()
            .name("Local Authority")
            .email("la@example.com")
            .address(testAddress())
            .phoneNumber(phoneNumber.toString())
            .organisation(previousOrganisation)
            .usingOtherOrg(YES)
            .representativeFirstName("Respondent")
            .representativeLastName("Solicitor")
            .build();

        private final CaseData caseData = CaseData.builder()
            .id(1L)
            .respondentPolicyData(RespondentPolicyData.builder()
                .respondentPolicy0(OrganisationPolicy.builder()
                    .organisation(previousOrganisation)
                    .orgPolicyCaseAssignedRole(caseRole)
                    .build())
                .build())
            .respondents1(List.of(
                element(respondentId, respondent),
                element(unchangedRespondentId, unchangedRespondent)
                ))
            .respondentLocalAuthority(respondentLA)
            .build();

        @Test
        void updateRespondentPolicy() {
            when(organisationService.findOrganisation(newOrgId))
                .thenReturn(Optional.of(uk.gov.hmcts.reform.rd.model.Organisation.builder()
                    .name(newOrgName)
                    .build()));

            Map<String, OrganisationPolicy> fields = underTest.updateRespondentPolicy(caseData, newOrgId,
                null, policyIndex);
            OrganisationPolicy updatedOrgPolicy = fields.get("respondentPolicy" + Integer.toString(policyIndex));
            assertThat(updatedOrgPolicy).isEqualTo(OrganisationPolicy.builder()
                .organisation(newOrganisation)
                .orgPolicyCaseAssignedRole(caseRole)
                .build());
        }

        @Test
        void updateRespondents1() {
            Respondent expectedRespondent = respondent.toBuilder()
                .party(respondent.getParty().toBuilder()
                    .firstName("Test")
                    .address(newAddress)
                    .build())
                .solicitor(respondent.getSolicitor().toBuilder()
                    .organisation(newOrganisation)
                    .telephoneNumber(newPhoneNumber)
                    .build())
                .build();

            Map<String, List<Element<Respondent>>> result = underTest.updateRespondents1(caseData, newOrgName,
                newOrgId, previousOrganisation.getOrganisationName(), previousOrganisation.getOrganisationID(),
                newPhoneNumber.getTelephoneNumber(), "Test", newAddress);

            assertThat(result).containsEntry("respondents1", List.of(
                element(respondentId, expectedRespondent),
                element(unchangedRespondentId, unchangedRespondent)
            ));
        }

        @Test
        void updateRespondents1SolicitorOrgOnly() {
            Respondent expectedRespondent = respondent.toBuilder()
                .solicitor(respondent.getSolicitor().toBuilder()
                    .organisation(newOrganisation)
                    .build())
                .build();

            Map<String, List<Element<Respondent>>> result = underTest.updateRespondents1(caseData, newOrgName,
                newOrgId, previousOrganisation.getOrganisationName(), previousOrganisation.getOrganisationID(),
                null, null, null);

            assertThat(result).containsEntry("respondents1", List.of(
                element(respondentId, expectedRespondent),
                element(unchangedRespondentId, unchangedRespondent)
            ));
        }

        @Test
        void updateRespondents1SolicitorPhoneOnly() {
            Respondent expectedRespondent = respondent.toBuilder()
                .solicitor(respondent.getSolicitor().toBuilder()
                    .telephoneNumber(newPhoneNumber)
                    .build())
                .build();

            Map<String, List<Element<Respondent>>> result = underTest.updateRespondents1(caseData, null,
                null, previousOrganisation.getOrganisationName(), previousOrganisation.getOrganisationID(),
                newPhoneNumber.getTelephoneNumber(), null, null);

            assertThat(result).containsEntry("respondents1", List.of(
                element(respondentId, expectedRespondent),
                element(unchangedRespondentId, unchangedRespondent)
            ));
        }

        @Test
        void updateRespondents1PartyFirstNameOnly() {
            Respondent expectedRespondent = respondent.toBuilder()
                .party(respondent.getParty().toBuilder()
                    .firstName("Test")
                    .build())
                .build();

            Map<String, List<Element<Respondent>>> result = underTest.updateRespondents1(caseData, null,
                null, previousOrganisation.getOrganisationName(), previousOrganisation.getOrganisationID(),
                null, "Test", null);

            assertThat(result).containsEntry("respondents1", List.of(
                element(respondentId, expectedRespondent),
                element(unchangedRespondentId, unchangedRespondent)
            ));
        }

        @Test
        void updateRespondents1PartyAddressOnly() {
            Respondent expectedRespondent = respondent.toBuilder()
                .party(respondent.getParty().toBuilder()
                    .address(newAddress)
                    .build())
                .build();

            Map<String, List<Element<Respondent>>> result = underTest.updateRespondents1(caseData, null,
                null, previousOrganisation.getOrganisationName(), previousOrganisation.getOrganisationID(),
                null, null, newAddress);

            assertThat(result).containsEntry("respondents1", List.of(
                element(respondentId, expectedRespondent),
                element(unchangedRespondentId, unchangedRespondent)
            ));
        }

        @Test
        void updateRespondentLAName() {
            RespondentLocalAuthority expectedRespondentLA = respondentLA.toBuilder()
                .name(newOrgName)
                .build();

            Map<String, RespondentLocalAuthority> result =
                underTest.updateRespondentLAName(caseData, newOrgName);

            assertThat(result).containsEntry("respondentLocalAuthority", expectedRespondentLA);
        }

        @Test
        void updateRespondentLAAddress() {
            RespondentLocalAuthority expectedRespondentLA = respondentLA.toBuilder()
                .address(newAddress)
                .build();

            Map<String, RespondentLocalAuthority> result =
                underTest.updateRespondentLAAddress(caseData, newAddress);

            assertThat(result).containsEntry("respondentLocalAuthority", expectedRespondentLA);
        }

        @Test
        void updateRespondentLAPhoneNumber() {
            RespondentLocalAuthority expectedRespondentLA = respondentLA.toBuilder()
                .phoneNumber(newPhoneNumber.toString())
                .build();

            Map<String, RespondentLocalAuthority> result =
                underTest.updateRespondentLAPhoneNumber(caseData, newPhoneNumber.toString());

            assertThat(result).containsEntry("respondentLocalAuthority", expectedRespondentLA);
        }

        @Test
        void updateRespondentLAOrg() {
            RespondentLocalAuthority expectedRespondentLA = respondentLA.toBuilder()
                .organisation(newOrganisation)
                .build();

            Map<String, RespondentLocalAuthority> result =
                underTest.updateRespondentLAOrg(caseData, newOrgName, newOrgId);

            assertThat(result).containsEntry("respondentLocalAuthority", expectedRespondentLA);
        }
    }

    @Nested
    class UpdateAdditionalApplicationsBundle {
        private final UUID respondentId = UUID.randomUUID();
        private final UUID bundleId = UUID.randomUUID();
        private final List<UUID> bundleIds = List.of(bundleId);
        private final Address oldAddress = Address.builder()
            .addressLine1("Line 1")
            .addressLine2("Line 2")
            .addressLine3("Line 3")
            .postcode("EC1A 1AA").build();
        private final Address newAddress = Address.builder()
            .addressLine1("Flat 1001")
            .addressLine2("Pinnacle Apartments")
            .addressLine3("Saffron Central Square")
            .postcode("CRO 2GE").build();
        private final Organisation oldOrg = Organisation.builder()
            .organisationID("ABCDEFG")
            .organisationName("Old Org Name")
            .build();
        private final String newOrgName = "New Org Name";
        private final String newOrgId = "HIJKLMN";
        private final Telephone oldPhone = Telephone.builder().telephoneNumber("01234567890").build();

        Respondent respondent = Respondent.builder()
            .party(RespondentParty.builder().firstName("First").address(oldAddress).build())
            .solicitor(RespondentSolicitor.builder().organisation(oldOrg).telephoneNumber(oldPhone).build())
            .build();

        private final Element<Respondent> respondentElement = element(respondentId, respondent);

        private final C2DocumentBundle c2Bundle = C2DocumentBundle.builder()
            .respondents(List.of(respondentElement)).build();

        private final Element<AdditionalApplicationsBundle> bundle = element(bundleId,
            AdditionalApplicationsBundle.builder().c2DocumentBundle(c2Bundle).build());

        private final CaseData caseData = CaseData.builder()
            .id(1L)
            .additionalApplicationsBundle(List.of(bundle))
            .build();

        @Test
        void updateAdditionalApplicationsRespondents() {
            Organisation newOrg = Organisation.builder().organisationName(newOrgName).organisationID(newOrgId).build();
            Telephone newPhone = Telephone.builder().telephoneNumber("09876543210").build();

            Element<Respondent> expectedRespondent = element(respondentId, respondent.toBuilder()
                .party(respondent.getParty().toBuilder()
                    .firstName(newOrgName)
                    .address(newAddress)
                    .build())
                .solicitor(respondent.getSolicitor().toBuilder()
                    .organisation(newOrg)
                    .telephoneNumber(newPhone)
                    .build())
                .build());

            Element<AdditionalApplicationsBundle> expectedBundle = element(bundleId, bundle.getValue().toBuilder()
                .c2DocumentBundle(c2Bundle.toBuilder().respondents(List.of(expectedRespondent)).build())
                .build());

            Map<String, List<Element<AdditionalApplicationsBundle>>> result =
                underTest.updateAdditionalApplications(caseData, bundleIds, newOrgName, newOrgId,
                    newAddress, newOrgName, "Old Org Name", "ABCDEFG", "09876543210");

            assertThat(result).containsEntry("additionalApplicationsBundle",
                List.of(expectedBundle));
        }

        @Test
        void updateAdditionalApplicationsRespondentSolicitorOrgOnly() {
            Organisation newOrg = Organisation.builder().organisationName(newOrgName).organisationID(newOrgId).build();

            Element<Respondent> expectedRespondent = element(respondentId, respondent.toBuilder()
                .solicitor(respondent.getSolicitor().toBuilder().organisation(newOrg).build())
                .build());

            Element<AdditionalApplicationsBundle> expectedBundle = element(bundleId, bundle.getValue().toBuilder()
                    .c2DocumentBundle(c2Bundle.toBuilder().respondents(List.of(expectedRespondent)).build())
                    .build());

            Map<String, List<Element<AdditionalApplicationsBundle>>> result =
                underTest.updateAdditionalApplications(caseData, bundleIds, newOrgName, newOrgId,
                    null, null, "Old Org Name", "ABCDEFG", null);

            assertThat(result).containsEntry("additionalApplicationsBundle",
                List.of(expectedBundle));
        }

        @Test
        void updateAdditionalApplicationsRespondentSolicitorPhoneOnly() {
            Telephone newPhone = Telephone.builder().telephoneNumber("09876543210").build();

            Element<Respondent> expectedRespondent = element(respondentId, respondent.toBuilder()
                .solicitor(respondent.getSolicitor().toBuilder().telephoneNumber(newPhone).build())
                .build());

            Element<AdditionalApplicationsBundle> expectedBundle = element(bundleId, bundle.getValue().toBuilder()
                .c2DocumentBundle(c2Bundle.toBuilder().respondents(List.of(expectedRespondent)).build())
                .build());

            Map<String, List<Element<AdditionalApplicationsBundle>>> result =
                underTest.updateAdditionalApplications(caseData, bundleIds, null, null,
                    null, null, "Old Org Name", "ABCDEFG", "09876543210");

            assertThat(result).containsEntry("additionalApplicationsBundle",
                List.of(expectedBundle));
        }

        @Test
        void updateAdditionalApplicationsRespondentPartyFirstNameOnly() {
            Element<Respondent> expectedRespondent = element(respondentId, respondent.toBuilder()
                .party(respondent.getParty().toBuilder().firstName(newOrgName).build())
                .build());

            Element<AdditionalApplicationsBundle> expectedBundle = element(bundleId, bundle.getValue().toBuilder()
                .c2DocumentBundle(c2Bundle.toBuilder().respondents(List.of(expectedRespondent)).build())
                .build());

            Map<String, List<Element<AdditionalApplicationsBundle>>> result =
                underTest.updateAdditionalApplications(caseData, bundleIds, null, null,
                    null, newOrgName, "Old Org Name", "ABCDEFG", null);

            assertThat(result).containsEntry("additionalApplicationsBundle",
                List.of(expectedBundle));
        }

        @Test
        void updateAdditionalApplicationsRespondentPartyAddressOnly() {
            Element<Respondent> expectedRespondent = element(respondentId, respondent.toBuilder()
                .party(respondent.getParty().toBuilder().address(newAddress).build())
                .build());

            Element<AdditionalApplicationsBundle> expectedBundle = element(bundleId, bundle.getValue().toBuilder()
                .c2DocumentBundle(c2Bundle.toBuilder().respondents(List.of(expectedRespondent)).build())
                .build());

            Map<String, List<Element<AdditionalApplicationsBundle>>> result =
                underTest.updateAdditionalApplications(caseData, bundleIds, null, null,
                    newAddress, null, "Old Org Name", "ABCDEFG", null);

            assertThat(result).containsEntry("additionalApplicationsBundle",
                List.of(expectedBundle));
        }

    }

    @Nested
    class UpdateLocalAuthority {
        private final String orgId1 = "ABCDEFG";
        private final String orgId2 = "TUVWXYZ";
        private final String orgId3 = "HIJKLM";
        private final String caseRole = "[LAMANAGING]";
        private final String newOrgName = "New Organisation Name";
        private final String prevOrgName = "Previous Organisation Name";
        private final String laCode = "AB";
        private final String newLACode = "SA";
        private final UUID elementId1 = UUID.randomUUID();
        private final UUID elementId2 = UUID.randomUUID();
        private final UUID elementId3 = UUID.randomUUID();

        private final Element<LocalAuthority> designatedLA = createLA(elementId1, orgId1,
            "Other Organisation Name", YES.getValue());
        private final Element<LocalAuthority> secondaryLA1 = createLA(elementId2, orgId2,
            "Other Organisation Name", NO.getValue());
        private final Element<LocalAuthority> secondaryLA2 = createLA(elementId3, orgId3,
            "Another Organisation Name", NO.getValue());

        private Organisation createOrg(String organisationId, String orgName) {
            return Organisation.builder().organisationID(organisationId).organisationName(orgName)
                .build();
        }

        private Element<LocalAuthority> createLA(UUID elementId, String organisationId,
                                                 String orgName, String designated) {
            return element(elementId, LocalAuthority.builder().id(organisationId).name(orgName).designated(designated)
                .build());
        }

        @Test
        void updateLocalAuthorityPolicy() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .localAuthorityPolicy(OrganisationPolicy.builder()
                    .organisation(createOrg(orgId1, prevOrgName))
                    .orgPolicyCaseAssignedRole(caseRole)
                    .build())
                .build();

            Map<String, OrganisationPolicy> updatedFields = underTest.updateLocalAuthorityPolicy(caseData, orgId1,
                null, newOrgName);
            OrganisationPolicy updatedLAPolicy = updatedFields.get("localAuthorityPolicy");

            assertThat(updatedLAPolicy).isEqualTo(OrganisationPolicy.builder()
                .organisation(createOrg(orgId1, newOrgName))
                .orgPolicyCaseAssignedRole(caseRole)
                .build());
        }

        @Test
        void updateDesignatedLocalAuthority() {
            List<Element<LocalAuthority>> localAuthorities = List.of(
                createLA(elementId1, orgId1, prevOrgName, YES.getValue()),
                secondaryLA1
            );
            CaseData caseData = CaseData.builder()
                .id(1L)
                .localAuthorities(localAuthorities)
                .build();
            Map<String, List<Element<LocalAuthority>>> updatedFields = underTest
                .updateLocalAuthority(caseData, prevOrgName, newOrgName);

            assertThat(updatedFields).containsEntry("localAuthorities", List.of(
                createLA(elementId1, orgId1, newOrgName, YES.getValue()),
                secondaryLA1
            ));
        }

        @Test
        void updateSecondaryLocalAuthority() {
            List<Element<LocalAuthority>> localAuthorities = List.of(
                designatedLA,
                createLA(elementId2, orgId2, prevOrgName, NO.getValue()),
                secondaryLA2
            );
            CaseData caseData = CaseData.builder()
                .id(1L)
                .localAuthorities(localAuthorities)
                .build();

            Map<String, List<Element<LocalAuthority>>> updatedFields = underTest
                .updateLocalAuthority(caseData, prevOrgName, newOrgName);

            assertThat(updatedFields).containsEntry("localAuthorities", List.of(
                designatedLA,
                createLA(elementId2, orgId2, newOrgName, NO.getValue()),
                secondaryLA2
            ));
        }

        @Test
        void updateCaseLocalAuthority() {
            Map<String, String> updatedFields = underTest.updateCaseLocalAuthority(newOrgName, laCode);
            String updatedCaseLAName = updatedFields.get("caseLocalAuthorityName");
            String updatedLACode = updatedFields.get("caseLocalAuthority");

            assertThat(updatedCaseLAName).isEqualTo(newOrgName);
            assertThat(updatedLACode).isEqualTo(laCode);
        }

        @Test
        void updateRelatingLA() {
            Map<String, String> updatedField = underTest.updateRelatingLA(newLACode);
            String updatedRelatingLA = updatedField.get("relatingLA");

            assertThat(updatedRelatingLA).isEqualTo(newLACode);
        }
    }

    @Nested
    class RemoveHearingOrderBundleDraft {

        private final UUID bundleIdToRemove = UUID.randomUUID();
        private final UUID bundleIdToKeep = UUID.randomUUID();
        private final UUID orderIdToRemove = UUID.randomUUID();
        private final UUID orderIdToKeep = UUID.randomUUID();

        private final Element<HearingOrder> orderToRemove = element(orderIdToRemove, HearingOrder.builder()
            .type(HearingOrderType.C21)
            .title("Draft order")
            .build());

        private final Element<HearingOrder> orderToKeep = element(orderIdToKeep, HearingOrder.builder()
            .type(HearingOrderType.C21)
            .title("Order to keep")
            .build());

        @Test
        void shouldClearBundlesWithNoOrdersPostMigration() {
            List<Element<HearingOrder>> orders = new ArrayList<>();
            orders.add(orderToRemove);
            CaseData caseData = CaseData.builder()
                .hearingOrdersBundlesDrafts(List.of(
                    element(bundleIdToRemove, HearingOrdersBundle.builder()
                        .orders(orders)
                        .build())
                ))
                .build();

            Map<String, Object> fields = underTest.removeHearingOrderBundleDraft(caseData, MIGRATION_ID,
                bundleIdToRemove, orderIdToRemove);

            assertThat(fields.get("hearingOrdersBundlesDrafts")).isEqualTo(List.of());
        }

        @Test
        @SuppressWarnings("unchecked")
        void shouldLeaveOtherOrdersIntact() {
            List<Element<HearingOrder>> orders = new ArrayList<>();
            orders.add(orderToKeep);
            orders.add(orderToRemove);

            CaseData caseData = CaseData.builder()
                .hearingOrdersBundlesDrafts(List.of(
                    element(bundleIdToRemove, HearingOrdersBundle.builder()
                        .orders(orders)
                        .build())
                ))
                .build();

            Map<String, Object> fields = underTest.removeHearingOrderBundleDraft(caseData, MIGRATION_ID,
                bundleIdToRemove, orderIdToRemove);

            List<Element<HearingOrdersBundle>> resultBundles = (List<Element<HearingOrdersBundle>>)
                fields.get("hearingOrdersBundlesDrafts");

            assertThat(resultBundles).hasSize(1);
            assertThat(resultBundles.get(0).getValue().getOrders()).containsExactly(orderToKeep);
        }

        @Test
        void shouldThrowExceptionIfNoBundleFound() {
            CaseData caseData = CaseData.builder()
                .hearingOrdersBundlesDrafts(List.of(
                    element(bundleIdToKeep, HearingOrdersBundle.builder()
                        .build())
                ))
                .build();

            assertThrows(AssertionError.class, () ->
                underTest.removeHearingOrderBundleDraft(caseData, MIGRATION_ID, bundleIdToRemove, orderIdToRemove));
        }

    }

    @Nested
    class RemoveDocumentsSentToParties {

        private final UUID partyId = UUID.randomUUID();
        private final UUID docIdToRemove = UUID.randomUUID();
        private final UUID docIdToKeep = UUID.randomUUID();

        private final Element<SentDocument> docToRemove = element(docIdToRemove, SentDocument.builder()
            .partyName("REMOVE")
            .build());

        private final Element<SentDocument> docToKeep = element(docIdToKeep, SentDocument.builder()
            .partyName("KEEP")
            .build());

        @Test
        void shouldClearDocumentsSentToPartiesWithNoDocumentsPostMigration() {
            List<Element<SentDocument>> orders = new ArrayList<>();
            orders.add(docToRemove);
            CaseData caseData = CaseData.builder()
                .documentsSentToParties(List.of(
                    element(partyId, SentDocuments.builder()
                        .documentsSentToParty(List.of(docToRemove))
                        .build())
                ))
                .build();

            Map<String, Object> fields = underTest.removeDocumentsSentToParties(caseData, MIGRATION_ID,
                partyId, List.of(docIdToRemove));

            assertThat(fields.get("documentsSentToParties")).isEqualTo(
                List.of(element(partyId, SentDocuments.builder().documentsSentToParty(List.of()).build())));
        }

        @Test
        @SuppressWarnings("unchecked")
        void shouldLeaveOtherDocsIntact() {
            List<Element<SentDocument>> documents = new ArrayList<>();
            documents.add(docToKeep);
            documents.add(docToRemove);

            CaseData caseData = CaseData.builder()
                .documentsSentToParties(List.of(
                    element(partyId, SentDocuments.builder()
                        .documentsSentToParty(documents)
                        .build())
                ))
                .build();

            Map<String, Object> fields = underTest.removeDocumentsSentToParties(caseData, MIGRATION_ID,
                partyId, List.of(docIdToRemove));

            List<Element<SentDocuments>> resultDocumentsSentToParties = (List<Element<SentDocuments>>)
                fields.get("documentsSentToParties");

            assertThat(resultDocumentsSentToParties).hasSize(1);
            assertThat(resultDocumentsSentToParties.get(0).getValue().getDocumentsSentToParty())
                .containsExactly(docToKeep);
        }

        @Test
        void shouldThrowExceptionIfNoDocumentFound() {
            CaseData caseData = CaseData.builder()
                .documentsSentToParties(List.of(element(partyId,
                    SentDocuments.builder()
                        .documentsSentToParty(List.of(element(UUID.randomUUID(),
                            SentDocument.builder().build()
                        )))
                        .build()
                )))
                .build();

            assertThrows(AssertionError.class, () ->
                underTest.removeDocumentsSentToParties(caseData, MIGRATION_ID, partyId,
                    List.of(docIdToRemove)));
        }

        @Test
        void shouldThrowExceptionIfNoPartyFound() {
            CaseData caseData = CaseData.builder()
                .documentsSentToParties(List.of(element(UUID.randomUUID(),
                    SentDocuments.builder()
                        .documentsSentToParty(List.of(element(
                            SentDocument.builder().build()
                        )))
                        .build()
                )))
                .build();

            assertThrows(AssertionError.class, () ->
                underTest.removeDocumentsSentToParties(caseData, MIGRATION_ID, partyId,
                    List.of(docIdToRemove)));
        }
    }

    @Nested
    class RemovePositionStatementChild {

        private final UUID docIdToRemove = UUID.randomUUID();
        private final UUID doc2IdToRemove = UUID.randomUUID();
        private final UUID docIdToKeep = UUID.randomUUID();

        private final Element<PositionStatementChild> docToRemove = element(docIdToRemove,
            PositionStatementChild.builder().build());
        private final Element<PositionStatementChild> doc2ToRemove = element(doc2IdToRemove,
            PositionStatementChild.builder().build());

        private final Element<PositionStatementChild> docToKeep = element(docIdToKeep,
            PositionStatementChild.builder().build());

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void shouldRemovePositionStatementChildByUUID(boolean isInLaList) {
            CaseData.CaseDataBuilder builder = CaseData.builder();
            if (isInLaList) {
                builder.hearingDocuments(HearingDocuments.builder().posStmtChildListLA(List.of(docToRemove)).build());
            } else {
                builder.hearingDocuments(HearingDocuments.builder().posStmtChildList(List.of(docToRemove)).build());
            }
            CaseData caseData = builder.build();

            Map<String, Object> fields = underTest.removePositionStatementChild(caseData, MIGRATION_ID, isInLaList,
                docIdToRemove);

            assertThat(fields.get("posStmtChildList" + (isInLaList ? "LA" : ""))).isEqualTo(List.of());
            assertThat(fields.get("posStmtChildList" + (isInLaList ? "" : "LA"))).isNull();
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void shouldRemovePositionStatementChildByUUIDs(boolean isInLaList) {
            List<Element<PositionStatementChild>> positionStatements = new ArrayList<>();
            positionStatements.add(docToRemove);
            positionStatements.add(doc2ToRemove);

            CaseData.CaseDataBuilder builder = CaseData.builder();
            if (isInLaList) {
                builder.hearingDocuments(HearingDocuments.builder().posStmtChildListLA(positionStatements).build());
            } else {
                builder.hearingDocuments(HearingDocuments.builder().posStmtChildList(positionStatements).build());
            }
            CaseData caseData = builder.build();

            Map<String, Object> fields = underTest.removePositionStatementChild(caseData, MIGRATION_ID, isInLaList,
                docIdToRemove, doc2IdToRemove);

            assertThat(fields.get("posStmtChildList" + (isInLaList ? "LA" : ""))).isEqualTo(List.of());
            assertThat(fields.get("posStmtChildList" + (isInLaList ? "" : "LA"))).isNull();
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        @SuppressWarnings("unchecked")
        void shouldLeaveOtherDocsIntact(boolean isInLaList) {
            List<Element<PositionStatementChild>> positionStatements = new ArrayList<>();
            positionStatements.add(docToKeep);
            positionStatements.add(docToRemove);

            CaseData.CaseDataBuilder builder = CaseData.builder();
            if (isInLaList) {
                builder.hearingDocuments(HearingDocuments.builder().posStmtChildListLA(positionStatements).build());
            } else {
                builder.hearingDocuments(HearingDocuments.builder().posStmtChildList(positionStatements).build());
            }
            CaseData caseData = builder.build();

            Map<String, Object> fields = underTest.removePositionStatementChild(caseData, MIGRATION_ID, isInLaList,
                docIdToRemove);

            List<Element<PositionStatementChild>> resultsPositionStatements =
                (List<Element<PositionStatementChild>>) fields.get("posStmtChildList" + (isInLaList ? "LA" : ""));

            assertThat(resultsPositionStatements).hasSize(1);
            assertThat(resultsPositionStatements).containsExactly(docToKeep);
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        @SuppressWarnings("unchecked")
        void shouldLeaveOtherDocsIntactWhenRemovingMultipleTargets(boolean isInLaList) {
            List<Element<PositionStatementChild>> positionStatements = new ArrayList<>();
            positionStatements.add(docToKeep);
            positionStatements.add(docToRemove);
            positionStatements.add(doc2ToRemove);

            CaseData.CaseDataBuilder builder = CaseData.builder();
            if (isInLaList) {
                builder.hearingDocuments(HearingDocuments.builder().posStmtChildListLA(positionStatements).build());
            } else {
                builder.hearingDocuments(HearingDocuments.builder().posStmtChildList(positionStatements).build());
            }
            CaseData caseData = builder.build();

            Map<String, Object> fields = underTest.removePositionStatementChild(caseData, MIGRATION_ID, isInLaList,
                docIdToRemove, doc2IdToRemove);

            List<Element<PositionStatementChild>> resultsPositionStatements =
                (List<Element<PositionStatementChild>>) fields.get("posStmtChildList" + (isInLaList ? "LA" : ""));

            assertThat(resultsPositionStatements).hasSize(1);
            assertThat(resultsPositionStatements).containsExactly(docToKeep);
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void shouldThrowExceptionIfDocumentNotFound(boolean isInLaList) {
            CaseData.CaseDataBuilder builder = CaseData.builder();
            if (isInLaList) {
                builder.hearingDocuments(HearingDocuments.builder()
                    .posStmtChildListLA(List.of(element(PositionStatementChild.builder().build()))).build());
            } else {
                builder.hearingDocuments(HearingDocuments.builder()
                    .posStmtChildList(List.of(element(PositionStatementChild.builder().build()))).build());
            }
            CaseData caseData = builder.build();

            assertThrows(AssertionError.class, () ->
                underTest.removePositionStatementChild(caseData, MIGRATION_ID, false, docIdToRemove));
        }
    }

    @Nested
    class RemovePositionStatementRespondent {

        private final UUID docIdToRemove = UUID.randomUUID();
        private final UUID doc2IdToRemove = UUID.randomUUID();
        private final UUID docIdToKeep = UUID.randomUUID();

        private final Element<PositionStatementRespondent> docToRemove = element(docIdToRemove,
            PositionStatementRespondent.builder().build());
        private final Element<PositionStatementRespondent> doc2ToRemove = element(doc2IdToRemove,
            PositionStatementRespondent.builder().build());

        private final Element<PositionStatementRespondent> docToKeep = element(docIdToKeep,
            PositionStatementRespondent.builder().build());

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void shouldRemovePositionStatementRespondentByUUID(boolean isInLaList) {
            CaseData.CaseDataBuilder builder = CaseData.builder();
            if (isInLaList) {
                builder.hearingDocuments(HearingDocuments.builder().posStmtRespListLA(List.of(docToRemove)).build());
            } else {
                builder.hearingDocuments(HearingDocuments.builder().posStmtRespList(List.of(docToRemove)).build());
            }
            CaseData caseData = builder.build();

            Map<String, Object> fields = underTest.removePositionStatementRespondent(caseData, MIGRATION_ID, isInLaList,
                docIdToRemove);

            assertThat(fields.get("posStmtRespList" + (isInLaList ? "LA" : ""))).isEqualTo(List.of());
            assertThat(fields.get("posStmtRespList" + (isInLaList ? "" : "LA"))).isNull();
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void shouldRemovePositionStatementRespondentByUUIDs(boolean isInLaList) {
            List<Element<PositionStatementRespondent>> positionStatements = new ArrayList<>();
            positionStatements.add(docToRemove);
            positionStatements.add(doc2ToRemove);

            CaseData.CaseDataBuilder builder = CaseData.builder();
            if (isInLaList) {
                builder.hearingDocuments(HearingDocuments.builder().posStmtRespListLA(positionStatements).build());
            } else {
                builder.hearingDocuments(HearingDocuments.builder().posStmtRespList(positionStatements).build());
            }
            CaseData caseData = builder.build();

            Map<String, Object> fields = underTest.removePositionStatementRespondent(caseData, MIGRATION_ID, isInLaList,
                docIdToRemove, doc2IdToRemove);

            assertThat(fields.get("posStmtRespList" + (isInLaList ? "LA" : ""))).isEqualTo(List.of());
            assertThat(fields.get("posStmtRespList" + (isInLaList ? "" : "LA"))).isNull();
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        @SuppressWarnings("unchecked")
        void shouldLeaveOtherDocsIntact(boolean isInLaList) {
            List<Element<PositionStatementRespondent>> positionStatements = new ArrayList<>();
            positionStatements.add(docToKeep);
            positionStatements.add(docToRemove);

            CaseData.CaseDataBuilder builder = CaseData.builder();
            if (isInLaList) {
                builder.hearingDocuments(HearingDocuments.builder().posStmtRespListLA(positionStatements).build());
            } else {
                builder.hearingDocuments(HearingDocuments.builder().posStmtRespList(positionStatements).build());
            }
            CaseData caseData = builder.build();

            Map<String, Object> fields = underTest.removePositionStatementRespondent(caseData, MIGRATION_ID, isInLaList,
                docIdToRemove);

            List<Element<PositionStatementRespondent>> resultsPositionStatements =
                (List<Element<PositionStatementRespondent>>) fields.get("posStmtRespList" + (isInLaList ? "LA" : ""));

            assertThat(resultsPositionStatements).hasSize(1);
            assertThat(resultsPositionStatements).containsExactly(docToKeep);
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        @SuppressWarnings("unchecked")
        void shouldLeaveOtherDocsIntactWhenRemovingMultipleTargets(boolean isInLaList) {
            List<Element<PositionStatementRespondent>> positionStatements = new ArrayList<>();
            positionStatements.add(docToKeep);
            positionStatements.add(docToRemove);
            positionStatements.add(doc2ToRemove);

            CaseData.CaseDataBuilder builder = CaseData.builder();
            if (isInLaList) {
                builder.hearingDocuments(HearingDocuments.builder().posStmtRespListLA(positionStatements).build());
            } else {
                builder.hearingDocuments(HearingDocuments.builder().posStmtRespList(positionStatements).build());
            }
            CaseData caseData = builder.build();

            Map<String, Object> fields = underTest.removePositionStatementRespondent(caseData, MIGRATION_ID, isInLaList,
                docIdToRemove, doc2IdToRemove);

            List<Element<PositionStatementRespondent>> resultsPositionStatements =
                (List<Element<PositionStatementRespondent>>) fields.get("posStmtRespList" + (isInLaList ? "LA" : ""));

            assertThat(resultsPositionStatements).hasSize(1);
            assertThat(resultsPositionStatements).containsExactly(docToKeep);
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void shouldThrowExceptionIfDocumentNotFound(boolean isInLaList) {
            CaseData.CaseDataBuilder builder = CaseData.builder();
            if (isInLaList) {
                builder.hearingDocuments(HearingDocuments.builder()
                    .posStmtRespListLA(List.of(element(PositionStatementRespondent.builder().build()))).build());
            } else {
                builder.hearingDocuments(HearingDocuments.builder()
                    .posStmtRespList(List.of(element(PositionStatementRespondent.builder().build()))).build());
            }
            CaseData caseData = builder.build();

            assertThrows(AssertionError.class, () ->
                underTest.removePositionStatementRespondent(caseData, MIGRATION_ID, false, docIdToRemove));
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemoveCaseNote {
        private final UUID noteIdToRemove0 = UUID.randomUUID();
        private final UUID noteIdToRemove1 = UUID.randomUUID();
        private final UUID missingNoteId = UUID.randomUUID();

        Element<CaseNote> createCaseNote(UUID noteId, String note) {
            return element(noteId, CaseNote.builder().note(note).build());
        }

        private final Element<CaseNote> noteToRemove0 = createCaseNote(noteIdToRemove0, "removeNote0");
        private final Element<CaseNote> noteToRemove1 = createCaseNote(noteIdToRemove1, "removeNote1");
        private final Element<CaseNote> testNote0 = createCaseNote(UUID.randomUUID(), "testNote0");
        private final Element<CaseNote> testNote1 = createCaseNote(UUID.randomUUID(), "testNote1");

        @Test
        void shouldRemoveCaseNoteWhenPresent() {
            CaseData caseData = CaseData.builder()
                .caseNotes(List.of(noteToRemove0))
                .build();

            Map<String, Object> updatedFields = underTest.removeCaseNote(caseData, MIGRATION_ID, noteIdToRemove0);

            assertThat(updatedFields).extracting("caseNotes").asList().hasSize(0);
        }

        @Test
        void shouldRemoveSingleCaseNoteFromList() {
            CaseData caseData = CaseData.builder()
                .caseNotes(List.of(testNote0, noteToRemove0, testNote1))
                .build();

            ReflectionTestUtils.setField(underTest, "caseNoteService", caseNoteService);
            when(caseNoteService.removeCaseNote(noteIdToRemove0, caseData.getCaseNotes()))
                .thenReturn(List.of(testNote0, testNote1));

            Map<String, Object> updatedFields = underTest.removeCaseNote(caseData, MIGRATION_ID, noteIdToRemove0);

            assertThat(updatedFields).containsEntry("caseNotes", List.of(testNote0, testNote1));
        }

        @Test
        void shouldThrowExceptionWhenCaseNoteNotPresent() {
            CaseData caseData = CaseData.builder()
                .caseNotes(List.of(testNote0, testNote1))
                .build();

            assertThrows(AssertionError.class, () -> underTest.removeCaseNote(caseData, MIGRATION_ID, noteIdToRemove0));
        }

        @Test
        void shouldRemoveBothTargetedCaseNotesAndPreserveOtherNote() {
            var originalNotes = List.of(noteToRemove0, noteToRemove1, testNote0);
            var notesAfterFirstRemoval = List.of(noteToRemove1, testNote0);
            var remainingNotes = List.of(testNote0);
            CaseData caseData = CaseData.builder().caseNotes(originalNotes).build();

            ReflectionTestUtils.setField(underTest, "caseNoteService", caseNoteService);

            when(caseNoteService.removeCaseNote(noteIdToRemove0, caseData.getCaseNotes()))
                .thenReturn(notesAfterFirstRemoval);
            when(caseNoteService.removeCaseNote(noteIdToRemove1, notesAfterFirstRemoval))
                .thenReturn(remainingNotes);

            Map<String, Object> updatedFields = underTest.removeCaseNotes(
                caseData, MIGRATION_ID, noteIdToRemove0, noteIdToRemove1
            );

            assertThat(updatedFields).containsEntry("caseNotes", remainingNotes);
        }

        @Test
        void shouldValidateBothCaseNotesBeforeRemovingEither() {
            CaseData caseData = CaseData.builder()
                .caseNotes(List.of(noteToRemove0))
                .build();

            assertThatThrownBy(() -> underTest.removeCaseNotes(
                caseData, MIGRATION_ID, noteIdToRemove0, missingNoteId
            ))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("case note " + missingNoteId + " not found");

            Mockito.verifyNoInteractions(caseNoteService);
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemoveHearingBooking {

        private final UUID hearingBookingToRemove = UUID.randomUUID();
        private final UUID otherHearingBookingId = UUID.randomUUID();

        @Test
        void shouldThrowAssertionErrorIfHearingBookingNotPresent() {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(otherHearingBookingId, HearingBooking.builder().build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(bookings)
                .build();

            assertThrows(AssertionError.class, () ->
                underTest.removeHearingBooking(caseData, MIGRATION_ID, hearingBookingToRemove));
        }

        @Test
        void shouldThrowAssertionErrorIfDuplicateHearingBookingFound() {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(hearingBookingToRemove, HearingBooking.builder().build()));
            bookings.add(element(hearingBookingToRemove, HearingBooking.builder().build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(bookings)
                .build();

            assertThrows(AssertionError.class, () ->
                underTest.removeHearingBooking(caseData, MIGRATION_ID, hearingBookingToRemove));
        }

        @Test
        void shouldThrowAssertionErrorIfNoHearingDetailsFound() {
            CaseData caseData = CaseData.builder()
                .hearingDetails(null)
                .build();

            assertThrows(AssertionError.class, () ->
                underTest.removeHearingBooking(caseData, MIGRATION_ID, hearingBookingToRemove));
        }

        @Test
        void shouldRemoveHearingBooking() {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(otherHearingBookingId, HearingBooking.builder().build()));
            bookings.add(element(hearingBookingToRemove, HearingBooking.builder().build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(bookings)
                .build();

            Map<String, Object> updatedFields = underTest.removeHearingBooking(caseData, MIGRATION_ID,
                hearingBookingToRemove);

            assertThat(updatedFields).extracting("hearingDetails").asList().hasSize(1);
            assertThat(updatedFields).extracting("hearingDetails").asList()
                .doesNotContainAnyElementsOf(List.of(hearingBookingToRemove));

        }

        @Test
        void shouldRemoveHearingBookingWithSingleHearing() {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(hearingBookingToRemove, HearingBooking.builder().build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(bookings)
                .build();

            Map<String, Object> updatedFields = underTest.removeHearingBooking(caseData, MIGRATION_ID,
                hearingBookingToRemove);

            assertThat(updatedFields).extracting("hearingDetails").asList().hasSize(0);
            assertThat(updatedFields).extracting("hearingDetails").asList()
                .doesNotContainAnyElementsOf(List.of(hearingBookingToRemove));
            assertThat(updatedFields).extracting("selectedHearingId").isNull();

        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemoveGatekeepingOrderUrgentHearingOrder {

        private final long caseId = 1L;
        private final String fileName = "Test Filname.pdf";

        @Test
        void shouldThrowAssertionIfOrderNotFound() {
            CaseData caseData = CaseData.builder()
                .id(caseId)
                .build();

            assertThrows(AssertionError.class, () ->
                underTest.verifyGatekeepingOrderUrgentHearingOrderExistWithGivenFileName(caseData, MIGRATION_ID,
                    fileName));
        }

        @Test
        void shouldThrowExceptionIfUrgentDirectionIsNullOrEmpty() {
            UUID documentId = UUID.randomUUID();
            CaseData caseData = CaseData.builder()
                .id(caseId)
                .build();

            assertThrows(AssertionError.class, () -> underTest
                .verifyUrgentDirectionsOrderExists(caseData, MIGRATION_ID, documentId));
        }

        @Test
        void shouldThrowExceptionIfStandardDirectionNotMatching() {
            UUID document1Id = UUID.randomUUID();
            String document2Url = "http://dm-store-prod.service.core-compute-prod.internal/documents/"
                + UUID.randomUUID();
            DocumentReference documentReference = DocumentReference.builder()
                .url(document2Url)
                .filename("Test Document")
                .build();

            CaseData caseData = CaseData.builder()
                .id(caseId)
                .urgentDirectionsOrder(
                    StandardDirectionOrder.builder()
                        .orderDoc(documentReference)
                        .build())
                .build();

            assertThrows(AssertionError.class, () -> underTest
                .verifyUrgentDirectionsOrderExists(caseData, MIGRATION_ID, document1Id));
        }

        @Test
        void shouldThrowAssertionIfOrderFileNameNotMatch() {
            CaseData caseData = CaseData.builder()
                .id(caseId)
                .urgentHearingOrder(UrgentHearingOrder.builder()
                    .order(DocumentReference.builder().filename("test").build())
                    .build())
                .build();

            assertThrows(AssertionError.class, () ->
                underTest.verifyGatekeepingOrderUrgentHearingOrderExistWithGivenFileName(caseData, MIGRATION_ID,
                    fileName));
        }

        @Test
        void shouldNotThrowIfUrgentHearingOrderFound() {
            CaseData caseData = CaseData.builder()
                .urgentHearingOrder(UrgentHearingOrder.builder()
                    .order(DocumentReference.builder().filename("test.pdf").build())
                    .build())
                .build();

            assertDoesNotThrow(() ->
                underTest.verifyGatekeepingOrderUrgentHearingOrderExistWithGivenFileName(caseData, MIGRATION_ID,
                    "test.pdf"));
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemoveGatekeepingOrderStandardDirectionOrder {

        private final long caseId = 1L;
        private final String fileName = "Test Filname.pdf";

        @Test
        void shouldThrowExceptionIfStandardDirectionOrderIsNullOrEmpty() {
            UUID documentId = UUID.randomUUID();
            CaseData caseData = CaseData.builder()
                .id(caseId)
                .build();

            assertThrows(AssertionError.class, () -> underTest
                .verifyStandardDirectionOrderExists(caseData, MIGRATION_ID, documentId));
        }

        @Test
        void shouldThrowExceptionIfStandardDirectionOrderNotMatching() {
            UUID document1Id = UUID.randomUUID();
            String document2Url = "http://dm-store-prod.service.core-compute-prod.internal/documents/"
                + UUID.randomUUID();
            DocumentReference documentReference = DocumentReference.builder()
                .url(document2Url)
                .filename("Test Document")
                .build();

            CaseData caseData = CaseData.builder()
                .id(caseId)
                .standardDirectionOrder(
                    StandardDirectionOrder.builder()
                        .orderDoc(documentReference)
                        .build())
                .build();

            assertThrows(AssertionError.class, () -> underTest
                .verifyStandardDirectionOrderExists(caseData, MIGRATION_ID, document1Id));
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemoveReturnApplication {

        private final long caseId = 1L;

        @Test
        void shouldThrowExceptionIfReturnApplicationIsNullOrEmpty() {
            UUID documentId = UUID.randomUUID();
            CaseData caseData = CaseData.builder()
                .id(caseId)
                .build();

            assertThrows(AssertionError.class, () -> underTest
                .verifyReturnApplicationExists(caseData, MIGRATION_ID, documentId));
        }

        @Test
        void shouldThrowExceptionIfReturnApplicationNotMatching() {
            UUID document1Id = UUID.randomUUID();
            String document2Url = "http://dm-store-prod.service.core-compute-prod.internal/documents/"
                + UUID.randomUUID();
            DocumentReference documentReference = DocumentReference.builder()
                .url(document2Url)
                .filename("Test Document")
                .build();

            CaseData caseData = CaseData.builder()
                .id(caseId)
                .returnApplication(
                    ReturnApplication.builder()
                        .document(documentReference)
                        .build())
                .build();

            assertThrows(AssertionError.class, () -> underTest
                .verifyReturnApplicationExists(caseData, MIGRATION_ID, document1Id));
        }

        @Test
        void shouldNotThrowExceptionIfReturnApplicationIsMatching() {
            UUID documentId = UUID.randomUUID();
            String documentUrl = "http://dm-store-prod.service.core-compute-prod.internal/documents/" + documentId;
            DocumentReference documentReference = DocumentReference.builder()
                .url(documentUrl)
                .filename("Test Document")
                .build();

            CaseData caseData = CaseData.builder()
                .id(caseId)
                .returnApplication(
                    ReturnApplication.builder()
                        .document(documentReference)
                        .build())
                .build();

            assertDoesNotThrow(() ->
                underTest.verifyReturnApplicationExists(caseData, MIGRATION_ID, documentId));
        }
    }

    @Nested
    class UpdateIncorrectCourtCodes {

        @Test
        void shouldUpdateIncorrectCourtCodeForBHC() {
            CaseData caseData = CaseData.builder()
                .court(Court.builder()
                    .name("Something")
                    .code("544")
                    .build())
                .localAuthorityPolicy(
                    OrganisationPolicy.builder()
                        .organisation(Organisation.builder().organisationID("0F6AZIR").build())
                        .build())
                .build();

            Map<String, Object> fields = underTest.updateIncorrectCourtCodes(caseData);

            assertThat(fields.get("court")).isEqualTo(Court.builder()
                .code("554")
                .name("Family Court sitting at Brighton")
                .build());
        }

        @Test
        void shouldUpdateIncorrectCourtCodeForWSX() {
            CaseData caseData = CaseData.builder()
                .court(Court.builder()
                    .name("Something")
                    .code("544")
                    .build())
                .localAuthorityPolicy(
                    OrganisationPolicy.builder()
                        .organisation(Organisation.builder().organisationID("HLT7S0M").build())
                        .build())
                .build();

            Map<String, Object> fields = underTest.updateIncorrectCourtCodes(caseData);

            assertThat(fields.get("court")).isEqualTo(Court.builder()
                .code("554")
                .name("Family Court Sitting at Brighton County Court")
                .build());
        }

        @Test
        void shouldUpdateIncorrectCourtCodeForBNT() {
            CaseData caseData = CaseData.builder()
                .court(Court.builder()
                    .name("Something")
                    .code("117")
                    .build())
                .localAuthorityPolicy(
                    OrganisationPolicy.builder()
                        .organisation(Organisation.builder().organisationID("SPUL3VV").build())
                        .build())
                .build();

            Map<String, Object> fields = underTest.updateIncorrectCourtCodes(caseData);

            assertThat(fields.get("court")).isEqualTo(Court.builder()
                .code("332")
                .name("Family Court Sitting at West London")
                .build());
        }

        @Test
        void shouldUpdateIncorrectCourtCodeForHRW() {
            CaseData caseData = CaseData.builder()
                .court(Court.builder()
                    .name("Something")
                    .code("117")
                    .build())
                .localAuthorityPolicy(
                    OrganisationPolicy.builder()
                        .organisation(Organisation.builder().organisationID("L3HSA4L").build())
                        .build())
                .build();

            Map<String, Object> fields = underTest.updateIncorrectCourtCodes(caseData);

            assertThat(fields.get("court")).isEqualTo(Court.builder()
                .code("332")
                .name("Family Court Sitting at West London")
                .build());
        }

        @Test
        void shouldUpdateIncorrectCourtCodeForHLW() {
            CaseData caseData = CaseData.builder()
                .court(Court.builder()
                    .name("Something")
                    .code("117")
                    .build())
                .localAuthorityPolicy(
                    OrganisationPolicy.builder()
                        .organisation(Organisation.builder().organisationID("6I4Z3OO").build())
                        .build())
                .build();

            Map<String, Object> fields = underTest.updateIncorrectCourtCodes(caseData);

            assertThat(fields.get("court")).isEqualTo(Court.builder()
                .code("332")
                .name("Family Court Sitting at West London")
                .build());
        }

        @Test
        void shouldUpdateIncorrectCourtCodeForRCT() {
            CaseData caseData = CaseData.builder()
                .court(Court.builder()
                    .name("Something")
                    .code("164")
                    .build())
                .localAuthorityPolicy(
                    OrganisationPolicy.builder()
                        .organisation(Organisation.builder().organisationID("68MNZN8").build())
                        .build())
                .build();

            Map<String, Object> fields = underTest.updateIncorrectCourtCodes(caseData);

            assertThat(fields.get("court")).isEqualTo(Court.builder()
                .code("159")
                .name("Family Court sitting at Cardiff")
                .build());
        }

        @Test
        void shouldUpdateIncorrectCourtCodeForBAD() {
            CaseData caseData = CaseData.builder()
                .court(Court.builder()
                    .name("Something")
                    .code("3403")
                    .build())
                .localAuthorityPolicy(
                    OrganisationPolicy.builder()
                        .organisation(Organisation.builder().organisationID("3FG3URQ").build())
                        .build())
                .build();

            Map<String, Object> fields = underTest.updateIncorrectCourtCodes(caseData);

            assertThat(fields.get("court")).isEqualTo(Court.builder()
                .code("121")
                .name("Family Court Sitting at East London Family Court")
                .build());
        }

        @Test
        void shouldThrowExceptionWhenCourtCodeAndOrganisationNotMatch() {
            CaseData caseData = CaseData.builder()
                .court(Court.builder()
                    .name("Something")
                    .code("544")
                    .build())
                .localAuthorityPolicy(
                    OrganisationPolicy.builder()
                        .organisation(Organisation.builder().organisationID("0F6AZIX").build())
                        .build())
                .build();

            assertThatThrownBy(() -> underTest.updateIncorrectCourtCodes(caseData))
                .isInstanceOf(AssertionError.class)
                .hasMessage("It does not match any migration conditions. (courtCode = 544, "
                    + "localAuthorityPolicy.organisation.organisationID = 0F6AZIX)");
        }

        @Test
        void shouldThrowExceptionWithoutLocalAuthorityPolicy() {
            CaseData caseData = CaseData.builder()
                .court(Court.builder()
                    .name("Something")
                    .code("544")
                    .build())
                .build();

            assertThatThrownBy(() -> underTest.updateIncorrectCourtCodes(caseData))
                .isInstanceOf(AssertionError.class)
                .hasMessage("The case does not have court or local authority policy's organisation.");
        }

        @Test
        void shouldThrowExceptionWithoutCourt() {
            CaseData caseData = CaseData.builder()
                .localAuthorityPolicy(
                    OrganisationPolicy.builder()
                        .organisation(Organisation.builder().organisationID("0F6AZIX").build())
                        .build())
                .build();

            assertThatThrownBy(() -> underTest.updateIncorrectCourtCodes(caseData))
                .isInstanceOf(AssertionError.class)
                .hasMessage("The case does not have court or local authority policy's organisation.");
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemoveCaseSummary {

        private final UUID hearingIdToRemove = UUID.randomUUID();

        @Test
        void shouldThrowExceptionWhenCaseSummaryNotPresent() {
            UUID otherHearingId1 = UUID.randomUUID();
            UUID otherHearingId2 = UUID.randomUUID();
            CaseData caseData = CaseData.builder()
                .hearingDocuments(HearingDocuments.builder()
                    .caseSummaryList(List.of(
                        element(otherHearingId1, CaseSummary.builder().build()),
                        element(otherHearingId2, CaseSummary.builder().build())
                    ))
                    .build())
                .build();

            assertThrows(AssertionError.class, () -> underTest.removeCaseSummaryByHearingId(caseData, MIGRATION_ID,
                hearingIdToRemove));
        }

        @Test
        void shouldRemoveCaseSummary() {
            UUID otherHearingId1 = UUID.randomUUID();
            List<Element<CaseSummary>> caseSummaries = new ArrayList<>();
            caseSummaries.add(element(otherHearingId1, CaseSummary.builder().build()));
            caseSummaries.add(element(hearingIdToRemove, CaseSummary.builder().build()));

            CaseData caseData = CaseData.builder()
                .hearingDocuments(HearingDocuments.builder()
                    .caseSummaryList(caseSummaries)
                    .build())
                .build();

            Map<String, Object> updatedFields = underTest.removeCaseSummaryByHearingId(caseData, MIGRATION_ID,
                hearingIdToRemove);

            assertThat(updatedFields).extracting("caseSummaryList").asList().hasSize(1);
            assertThat(updatedFields).extracting("caseSummaryList").asList()
                .doesNotContainAnyElementsOf(List.of(hearingIdToRemove));
        }

        @Test
        void shouldRemoveSingleCaseSummary() {
            List<Element<CaseSummary>> caseSummaries = new ArrayList<>();
            caseSummaries.add(element(hearingIdToRemove, CaseSummary.builder().build()));

            CaseData caseData = CaseData.builder()
                .hearingDocuments(HearingDocuments.builder()
                    .caseSummaryList(caseSummaries)
                    .build())
                .build();

            Map<String, Object> updatedFields = underTest.removeCaseSummaryByHearingId(caseData, MIGRATION_ID,
                hearingIdToRemove);

            assertThat(updatedFields).extracting("caseSummaryList").asList().hasSize(0);
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RevertChildExtensionDate {
        LocalDate completeDate = LocalDate.of(2023, 1, 1);
        LocalDate revertedDate = LocalDate.of(2022, 1, 1);

        CaseExtensionReasonList extensionReason = CaseExtensionReasonList.DELAY_IN_CASE_OR_IMPACT_ON_CHILD;
        CaseExtensionReasonList revertedReason = CaseExtensionReasonList.NO_EXTENSION;

        Element<Child> targetChild1 = element(UUID.randomUUID(), Child.builder()
            .party(ChildParty.builder()
                .completionDate(completeDate)
                .extensionReason(extensionReason)
                .build())
            .build());

        Element<Child> otherChild = element(UUID.randomUUID(), Child.builder()
            .party(ChildParty.builder()
                .completionDate(completeDate)
                .extensionReason(extensionReason)
                .build())
            .build());

        @Test
        void shouldRevertChildCompletionDate() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .children1(List.of(targetChild1, otherChild))
                .build();

            Map<String, Object> resultMap = underTest.revertChildExtensionDate(caseData, MIGRATION_ID,
                targetChild1.getId().toString(), revertedDate, revertedReason);

            assertThat(resultMap).isEqualTo(Map.of(
                "children1", List.of(
                    element(targetChild1.getId(), Child.builder()
                        .party(ChildParty.builder()
                            .completionDate(revertedDate)
                            .extensionReason(revertedReason)
                            .build())
                        .build()),
                    otherChild
                )));
        }

        @Test
        void shouldRevertChildNullExtensionReason() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .children1(List.of(targetChild1, otherChild))
                .build();

            Map<String, Object> resultMap = underTest.revertChildExtensionDate(caseData, MIGRATION_ID,
                targetChild1.getId().toString(), revertedDate, null);

            assertThat(resultMap).isEqualTo(Map.of(
                "children1", List.of(
                    element(targetChild1.getId(), Child.builder()
                        .party(ChildParty.builder()
                            .completionDate(revertedDate)
                            .extensionReason(null)
                            .build())
                        .build()),
                    otherChild
                )));
        }

        @Test
        void shouldThrowExceptionIfChildNotFound() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .children1(List.of(otherChild))
                .build();

            assertThatThrownBy(() -> underTest.revertChildExtensionDate(caseData, MIGRATION_ID,
                targetChild1.getId().toString(), revertedDate, revertedReason))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format(
                    "Migration {id = %s}, case reference = %s} child %s not found",
                    MIGRATION_ID, 1L, targetChild1.getId()));
        }

        @Test
        void shouldThrowExceptionIfNoChildren() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .build();

            assertThatThrownBy(() -> underTest.revertChildExtensionDate(caseData, MIGRATION_ID,
                targetChild1.getId().toString(), revertedDate, revertedReason))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format(
                    "Migration {id = %s, case reference = %s} doesn't have children",
                    MIGRATION_ID, 1L));
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemovePlacementApplication {
        private final UUID placementToRemove = UUID.randomUUID();
        private final UUID placementToRemain = UUID.randomUUID();

        @Test
        void shouldOnlyRemoveSelectPlacement() {
            var placementRemaining = element(placementToRemain, Placement.builder()
                .build());

            List<Element<Placement>> placements = List.of(
                element(placementToRemove, Placement.builder()
                    .build()), placementRemaining);

            List<Element<Placement>> placementsRemaining = List.of(placementRemaining);

            CaseData caseData = CaseData.builder()
                .placementEventData(PlacementEventData.builder()
                    .placements(placements)
                    .build())
                .build();

            Map<String, Object> updatedFields = underTest.removeSpecificPlacements(caseData, placementToRemove);

            assertThat(updatedFields).extracting("placements").asList().hasSize(1)
                .isEqualTo(placementsRemaining);
            assertThat(updatedFields).extracting("placementsNonConfidential").asList()
                .hasSize(1).isEqualTo(placementsRemaining);
            assertThat(updatedFields).extracting("placementsNonConfidentialNotices").asList()
                .hasSize(1).isEqualTo(placementsRemaining);
        }

        @Test
        void shouldRemovePlacementWhenSelectedPlacementIsTheLastOne() {
            List<Element<Placement>> placements = List.of(
                element(placementToRemove, Placement.builder()
                    .build())
            );

            CaseData caseData = CaseData.builder()
                .placementEventData(PlacementEventData.builder()
                    .placements(placements)
                    .build())
                .build();

            Map<String, Object> updatedFields = underTest.removeSpecificPlacements(caseData, placementToRemove);

            assertThat(updatedFields).extracting("placements").isNull();
            assertThat(updatedFields).extracting("placementsNonConfidential").isNull();
            assertThat(updatedFields).extracting("placementsNonConfidentialNotices").isNull();
        }
    }

    @Nested
    class RemoveDraftUploadedCMO {

        private final UUID orderIdToRemove = UUID.randomUUID();
        private final UUID orderIdToKeep = UUID.randomUUID();

        private final Element<HearingOrder> orderToRemove = element(orderIdToRemove, HearingOrder.builder().build());

        private final Element<HearingOrder> orderToKeep = element(orderIdToKeep, HearingOrder.builder().build());

        @Test
        void shouldClearDraftUploadedCMOsWithNoOrderPostMigration() {
            List<Element<HearingOrder>> hearingOrders = new ArrayList<>();
            hearingOrders.add(orderToRemove);
            CaseData caseData = CaseData.builder()
                .draftUploadedCMOs(List.of(orderToRemove))
                .build();

            Map<String, Object> fields = underTest.removeDraftUploadedCMOs(caseData, MIGRATION_ID,
                orderIdToRemove);

            assertThat(fields.get("draftUploadedCMOs")).isEqualTo(List.of());
        }

        @Test
        @SuppressWarnings("unchecked")
        void shouldLeaveOtherOrdersIntact() {
            List<Element<HearingOrder>> draftUploadedCMOs = new ArrayList<>();
            draftUploadedCMOs.add(orderToKeep);
            draftUploadedCMOs.add(orderToRemove);

            CaseData caseData = CaseData.builder()
                .draftUploadedCMOs(draftUploadedCMOs)
                .build();

            Map<String, Object> fields = underTest.removeDraftUploadedCMOs(caseData, MIGRATION_ID,
                orderIdToRemove);

            List<Element<HearingOrder>> result =
                (List<Element<HearingOrder>>) fields.get("draftUploadedCMOs");

            assertThat(result).hasSize(1);
            assertThat(result).containsExactly(orderToKeep);
        }

        @Test
        void shouldThrowExceptionIfNoOrderFound() {
            CaseData caseData = CaseData.builder()
                .draftUploadedCMOs(List.of())
                .build();

            assertThrows(AssertionError.class, () ->
                underTest.removeDraftUploadedCMOs(caseData, MIGRATION_ID,
                    orderIdToRemove));
        }
    }

    @Nested
    class RemoveHearingOrdersBundlesDraft {

        private final UUID orderIdToRemove = UUID.randomUUID();
        private final UUID orderIdToKeep = UUID.randomUUID();

        private final Element<HearingOrdersBundle> bundleToRemove = element(orderIdToRemove,
            HearingOrdersBundle.builder().build());

        private final Element<HearingOrdersBundle> bundleToKeep = element(orderIdToKeep,
            HearingOrdersBundle.builder().build());

        @Test
        void shouldClearHearingOrderBundleWithNoOrderPostMigration() {
            CaseData caseData = CaseData.builder()
                .hearingOrdersBundlesDrafts(List.of(bundleToRemove))
                .build();

            Map<String, Object> fields = underTest.removeHearingOrdersBundlesDrafts(caseData, MIGRATION_ID,
                orderIdToRemove);

            assertThat(fields.get("hearingOrdersBundlesDrafts")).isEqualTo(List.of());
        }

        @Test
        @SuppressWarnings("unchecked")
        void shouldLeaveOtherOrdersIntact() {
            List<Element<HearingOrdersBundle>> hearingOrdersBundlesDrafts = new ArrayList<>();
            hearingOrdersBundlesDrafts.add(bundleToKeep);
            hearingOrdersBundlesDrafts.add(bundleToRemove);

            CaseData caseData = CaseData.builder()
                .hearingOrdersBundlesDrafts(hearingOrdersBundlesDrafts)
                .build();

            Map<String, Object> fields = underTest.removeHearingOrdersBundlesDrafts(caseData, MIGRATION_ID,
                orderIdToRemove);

            List<Element<HearingOrdersBundle>> result =
                (List<Element<HearingOrdersBundle>>) fields.get("hearingOrdersBundlesDrafts");

            assertThat(result).hasSize(1);
            assertThat(result).containsExactly(bundleToKeep);
        }

        @Test
        void shouldThrowExceptionIfNoOrderFound() {
            CaseData caseData = CaseData.builder()
                .hearingOrdersBundlesDrafts(List.of())
                .build();

            assertThrows(AssertionError.class, () ->
                underTest.removeHearingOrdersBundlesDrafts(caseData, MIGRATION_ID,
                    orderIdToRemove));
        }
    }

    static Stream<Arguments> createPossibleOrderType() {
        String invalidOrderType = "EDUCATION_SUPERVISION__ORDER";
        String validOrderType = "EDUCATION_SUPERVISION_ORDER";
        return Stream.of(
            Arguments.of(List.of(invalidOrderType), List.of(validOrderType)),
            Arguments.of(List.of(invalidOrderType, "DEF"), List.of(validOrderType, "DEF")),
            Arguments.of(List.of("ABC", invalidOrderType), List.of("ABC", validOrderType)),
            Arguments.of(List.of("ABC", invalidOrderType, "DEF"), List.of("ABC", validOrderType, "DEF"))
        );
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class FixOrderTypeTypo {

        @ParameterizedTest
        @SuppressWarnings("unchecked")
        @MethodSource("uk.gov.hmcts.reform.fpl.service.MigrateCaseServiceTest#createPossibleOrderType")
        void shouldChangeInvalidOrderType(List<String> orderType, List<String> expectedOrderType) {
            CaseDetails caseDetails = CaseDetails.builder().data(
                Map.of("orders", Map.of("orderType", orderType))
            ).build();

            assertThat(underTest.fixOrderTypeTypo(MIGRATION_ID, caseDetails)).containsEntry("orders",
                Map.of("orderType", expectedOrderType));
        }

        @Test
        void shouldThrowAssertionErrorIfOrdersMissing() {
            CaseDetails caseDetails = CaseDetails.builder().data(Map.of()).build();

            assertThatThrownBy(() -> underTest.fixOrderTypeTypo(MIGRATION_ID, caseDetails))
                .isInstanceOf(AssertionError.class)
                .hasMessage("Migration {id = test-migration}, case does not have [orders]");
        }

        @Test
        void shouldThrowAssertionErrorIfOrderTypeMissing() {
            Map<String, Object> orders = new HashMap<>();
            orders.put("orders", Map.of());
            CaseDetails caseDetails = CaseDetails.builder().data(orders).build();

            assertThatThrownBy(() -> underTest.fixOrderTypeTypo(MIGRATION_ID, caseDetails))
                .isInstanceOf(AssertionError.class)
                .hasMessage("Migration {id = test-migration}, case does not have [orders.orderType] "
                    + "or missing target invalid order type [EDUCATION_SUPERVISION__ORDER]");
        }

        @Test
        void shouldThrowAssertionErrorIfCaseDoesNotContainInvalidOrderType() {
            Map<String, Object> orders = new HashMap<>();
            orders.put("orders", Map.of("orderType", List.of("ABC")));
            CaseDetails caseDetails = CaseDetails.builder().data(orders).build();

            assertThatThrownBy(() -> underTest.fixOrderTypeTypo(MIGRATION_ID, caseDetails))
                .isInstanceOf(AssertionError.class)
                .hasMessage("Migration {id = test-migration}, case does not have [orders.orderType] "
                    + "or missing target invalid order type [EDUCATION_SUPERVISION__ORDER]");
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemoveJudicialMessage {
        final Element<JudicialMessage> message1 = element(JudicialMessage.builder().build());
        final Element<JudicialMessage> message2 = element(JudicialMessage.builder().build());
        final Element<JudicialMessage> mesageToBeRemoved = element(JudicialMessage.builder().build());

        @Test
        void shouldRemoveJudicialMessage() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .judicialMessages(List.of(message1, message2, mesageToBeRemoved))
                .build();

            Map<String, Object> updates =
                underTest.removeJudicialMessage(caseData, MIGRATION_ID, mesageToBeRemoved.getId().toString());
            assertThat(updates).extracting("judicialMessages").asList().containsExactly(message1, message2);
        }

        @Test
        void shouldRemoveJudicialMessageIfOnlyOneMessageExist() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .judicialMessages(List.of(mesageToBeRemoved))
                .build();

            Map<String, Object> updates =
                underTest.removeJudicialMessage(caseData, MIGRATION_ID, mesageToBeRemoved.getId().toString());
            assertThat(updates).extracting("judicialMessages").asList().isEmpty();
        }

        @Test
        void shouldThrowExceptionWhenNull() {
            CaseData caseData = CaseData.builder().id(1L).build();

            assertThatThrownBy(() ->
                underTest.removeJudicialMessage(caseData, MIGRATION_ID, mesageToBeRemoved.getId().toString()))
                .isInstanceOf(AssertionError.class);
        }

        @Test
        void shouldThrowExceptionWhenMessageNotFound() {
            CaseData caseData = CaseData.builder().id(1L).build();

            assertThatThrownBy(() ->
                underTest.removeJudicialMessage(caseData, MIGRATION_ID, mesageToBeRemoved.getId().toString()))
                .isInstanceOf(AssertionError.class)
                .hasMessage("Migration {id = " + MIGRATION_ID + ", case reference = 1}, judicial message "
                    + mesageToBeRemoved.getId() + " not found");
        }

        @Test
        void shouldRemoveClosedJudicialMessage() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .closedJudicialMessages(List.of(message1, message2, mesageToBeRemoved))
                .build();

            Map<String, Object> updates =
                underTest.removeClosedJudicialMessage(caseData, MIGRATION_ID, mesageToBeRemoved.getId().toString());
            assertThat(updates).extracting("closedJudicialMessages").asList().containsExactly(message1, message2);
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemoveSkeletonArgument {
        private final Element<SkeletonArgument> skeletonArgument1 = element(SkeletonArgument.builder().build());
        private final Element<SkeletonArgument> skeletonArgument2 = element(SkeletonArgument.builder().build());
        private final Element<SkeletonArgument> skeletonArgumentToBeRemoved =
            element(SkeletonArgument.builder().build());

        @Test
        void shouldRemoveSkeletonArgument() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .hearingDocuments(HearingDocuments.builder()
                    .skeletonArgumentList(List.of(skeletonArgument1, skeletonArgument2, skeletonArgumentToBeRemoved))
                    .build())
                .build();

            Map<String, Object> updatedFields = underTest.removeSkeletonArgument(caseData,
                skeletonArgumentToBeRemoved.getId().toString(), MIGRATION_ID);

            assertThat(updatedFields).extracting("skeletonArgumentList").asList()
                .containsExactly(skeletonArgument1, skeletonArgument2);
        }

        @Test
        void shouldRemoveSkeletonArgumentIfOnlyOneExist() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .hearingDocuments(HearingDocuments.builder()
                    .skeletonArgumentList(List.of(skeletonArgumentToBeRemoved))
                    .build())
                .build();

            Map<String, Object> updatedFields = underTest.removeSkeletonArgument(caseData,
                skeletonArgumentToBeRemoved.getId().toString(), MIGRATION_ID);

            assertThat(updatedFields).extracting("skeletonArgumentList").asList().isEmpty();
        }

        @Test
        void shouldThrowExceptionIfSkeletonArgumentNotExist() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .hearingDocuments(HearingDocuments.builder()
                    .skeletonArgumentList(List.of(skeletonArgument1, skeletonArgument2))
                    .build())
                .build();

            assertThatThrownBy(() -> underTest.removeSkeletonArgument(caseData,
                skeletonArgumentToBeRemoved.getId().toString(), MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s}, skeleton argument %s not found",
                    MIGRATION_ID, 1, skeletonArgumentToBeRemoved.getId().toString()));
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemoveNoticeOfProceedingsBundle {
        private final Element<DocumentBundle> noticeOfProceedings1 =
            element(DocumentBundle.builder().build());
        private final Element<DocumentBundle> noticeOfProceedings2 =
            element(DocumentBundle.builder().build());
        private final Element<DocumentBundle> noticeOfProceedingsToBeRemoved =
            element(DocumentBundle.builder().build());

        @Test
        void shouldRemoveNoticeOfProceedingsBundle() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .noticeOfProceedingsBundle(List.of(noticeOfProceedings1, noticeOfProceedings2,
                    noticeOfProceedingsToBeRemoved))
                .build();

            Map<String, Object> updatedFields = underTest.removeNoticeOfProceedingsBundle(caseData,
                noticeOfProceedingsToBeRemoved.getId().toString(), MIGRATION_ID);

            assertThat(updatedFields).extracting("noticeOfProceedingsBundle").asList()
                .containsExactly(noticeOfProceedings1, noticeOfProceedings2);
        }

        @Test
        void shouldRemoveNoticeOfProceedingsBundleIfOnlyOneExists() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .noticeOfProceedingsBundle(List.of(noticeOfProceedingsToBeRemoved))
                .build();

            Map<String, Object> updatedFields = underTest.removeNoticeOfProceedingsBundle(caseData,
                noticeOfProceedingsToBeRemoved.getId().toString(), MIGRATION_ID);

            assertThat(updatedFields).extracting("noticeOfProceedingsBundle").asList().isEmpty();
        }

        @Test
        void shouldThrowExceptionIfNoticeOfProceedingsBundleDoesNotExist() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .noticeOfProceedingsBundle(List.of(noticeOfProceedings1, noticeOfProceedings2))
                .build();

            assertThatThrownBy(() -> underTest.removeNoticeOfProceedingsBundle(caseData,
                noticeOfProceedingsToBeRemoved.getId().toString(), MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s},"
                        + " notice of proceedings bundle %s not found",
                    MIGRATION_ID, 1, noticeOfProceedingsToBeRemoved.getId().toString()));
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemoveDocumentFiledOnIssue {
        private final Element<ManagedDocument> document1 =
            element(ManagedDocument.builder().build());
        private final Element<ManagedDocument> document2 =
            element(ManagedDocument.builder().build());
        private final Element<ManagedDocument> documentToBeRemoved =
            element(ManagedDocument.builder().build());

        @Test
        void shouldRemoveDocumentFiledOnIssue() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .documentsFiledOnIssueList(List.of(document1, document2,
                    documentToBeRemoved))
                .build();

            Map<String, Object> updatedFields = underTest.removeDocumentFiledOnIssue(caseData,
                documentToBeRemoved.getId(), MIGRATION_ID);

            assertThat(updatedFields).extracting("documentsFiledOnIssueList").asList()
                .containsExactly(document1, document2);
        }

        @Test
        void shouldRemoveDocumentFiledOnIssueIfOnlyOneExists() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .documentsFiledOnIssueList(List.of(documentToBeRemoved))
                .build();

            Map<String, Object> updatedFields = underTest.removeDocumentFiledOnIssue(caseData,
                documentToBeRemoved.getId(), MIGRATION_ID);

            assertThat(updatedFields).extracting("documentsFiledOnIssueList").asList().isEmpty();
        }

        @Test
        void shouldThrowExceptionIfNoticeOfProceedingsBundleDoesNotExist() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .documentsFiledOnIssueList(List.of(document1, document2))
                .build();

            assertThatThrownBy(() -> underTest.removeDocumentFiledOnIssue(caseData,
                documentToBeRemoved.getId(), MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s},"
                        + " document filed on issue %s not found",
                    MIGRATION_ID, 1, documentToBeRemoved.getId()));
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_METHOD)
    @Nested
    class AddCourt {

        @Test
        void shouldGetCourtFieldToUpdate() {
            Court court = Court.builder().code("165").name("Carlisle").build();
            when(courtService.getCourt("165")).thenReturn(Optional.of(court));

            Map<String, Object> updatedFields = underTest.addCourt("165");

            assertThat(updatedFields).extracting("court").isEqualTo(court);
        }

        @Test
        void shouldThrowExceptionIfCourtNotFound() {
            when(courtService.getCourt("NOTCOURT")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> underTest.addCourt("NOTCOURT"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Court not found with ID NOTCOURT");
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemoveCourtBundleByBundleId {

        private UUID hearingId = UUID.randomUUID();

        private UUID targetBundleId = UUID.randomUUID();

        private final Element<CourtBundle> cb1 = element(CourtBundle.builder()
            .document(DocumentReference.builder().build()).build());
        private final Element<CourtBundle> cb2 = element(CourtBundle.builder()
            .document(DocumentReference.builder().build()).build());

        private final Element<HearingCourtBundle> singleCbHearingCourtBundle = element(hearingId,
            HearingCourtBundle.builder().courtBundle(List.of(
                    element(targetBundleId, CourtBundle.builder().document(DocumentReference.builder().build()).build())
                ))
                .build());

        private final Element<HearingCourtBundle> mixedCourtBundlesHearingCourtBundle = element(hearingId,
            HearingCourtBundle.builder().courtBundle(List.of(cb1, cb2,
                    element(targetBundleId, CourtBundle.builder().document(DocumentReference.builder().build()).build())
                ))
                .build());

        private final Element<HearingCourtBundle> expectedHearingCourtBundle = element(hearingId,
            HearingCourtBundle.builder().courtBundle(List.of(cb1, cb2)).build());

        @Test
        void shouldRemoveTargetedCourtBundleWithOtherCourtBundleInTheSameHearing() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .hearingDocuments(HearingDocuments.builder()
                    .courtBundleListV2(List.of(mixedCourtBundlesHearingCourtBundle))
                    .build())
                .build();

            Map<String, Object> updatedFields = underTest.removeCourtBundleByBundleId(caseData, MIGRATION_ID,
                hearingId, targetBundleId);

            assertThat(updatedFields).extracting("courtBundleListV2").asList()
                .containsExactly(expectedHearingCourtBundle);
        }

        @Test
        void shouldRemoveTargetedCourtBundleIfItIsTheOnlyCourtBundle() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .hearingDocuments(HearingDocuments.builder()
                    .courtBundleListV2(List.of(singleCbHearingCourtBundle))
                    .build())
                .build();

            Map<String, Object> updatedFields = underTest.removeCourtBundleByBundleId(caseData, MIGRATION_ID,
                hearingId, targetBundleId);

            assertThat(updatedFields).extracting("courtBundleListV2")
                .isNull();
        }

        @Test
        void shouldThrowExceptionIfTargetHearingNotExist() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .hearingDocuments(HearingDocuments.builder()
                    .courtBundleListV2(List.of(mixedCourtBundlesHearingCourtBundle))
                    .build())
                .build();

            assertThatThrownBy(() -> underTest.removeCourtBundleByBundleId(caseData, MIGRATION_ID,
                UUID.randomUUID(), targetBundleId))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format(
                    "Migration {id = %s, case reference = %s}, hearing not found",
                    MIGRATION_ID, 1, hearingId));
        }

        @Test
        void shouldThrowExceptionIfTargetCourtBundleNotExist() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .hearingDocuments(HearingDocuments.builder()
                    .courtBundleListV2(List.of(mixedCourtBundlesHearingCourtBundle))
                    .build())
                .build();

            assertThatThrownBy(() -> underTest.removeCourtBundleByBundleId(caseData, MIGRATION_ID,
                hearingId, UUID.randomUUID()))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format(
                    "Migration {id = %s, case reference = %s}, hearing court bundle not found",
                    MIGRATION_ID, 1, targetBundleId));
        }
    }

    @Nested
    class MigrateRelatingLA {

        CaseData caseData = CaseData.builder()
            .id(1234L)
            .build();

        @Test
        void shouldThrowExceptionIfCaseNotInConfig() {
            when(migrateRelatingLAService.getRelatingLAString("1234")).thenReturn(Optional.empty());
            assertThatThrownBy(() -> underTest.addRelatingLA(MIGRATION_ID, caseData.getId()))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s}, case not found in migration list",
                    MIGRATION_ID, "1234"));
        }

        @Test
        void shouldPopulateRelatingLAIfCaseNotInConfig() {
            when(migrateRelatingLAService.getRelatingLAString("1234")).thenReturn(Optional.of("ABC"));

            Map<String, Object> updatedFields = underTest.addRelatingLA(MIGRATION_ID, caseData.getId());

            assertThat(updatedFields).extracting("relatingLA").isEqualTo("ABC");
        }

    }

    @Nested
    class RemoveSealedCMO {
        private final Element<HearingOrder> sealedCmo1 = ElementUtils.element(HearingOrder.builder().build());
        private final Element<HearingOrder> sealedCmo2 = ElementUtils.element(HearingOrder.builder().build());
        private final List<Element<HearingOrder>> sealedCmos = List.of(sealedCmo1, sealedCmo2);
        private final List<Element<HearingOrder>> orderToBeSent = List.of(sealedCmo1, sealedCmo2);

        @Test
        void shouldRemoveSealedCMO() {
            CaseData caseData = CaseData.builder().id(1L)
                .sealedCMOs(sealedCmos)
                .ordersToBeSent(orderToBeSent)
                .build();

            Map<String, Object> updatedFields = underTest.removeSealedCMO(caseData, MIGRATION_ID, sealedCmo1.getId(),
                true);

            List<Element<HearingOrder>> expectedList = List.of(sealedCmo2);

            assertThat(updatedFields).extracting("sealedCMOs").isEqualTo(expectedList);
            assertThat(updatedFields).extracting("ordersToBeSent").isEqualTo(expectedList);
        }

        @Test
        void shouldRemoveSealedCMOIfNoOrdersToBeSent() {
            CaseData caseData = CaseData.builder().id(1L)
                .sealedCMOs(sealedCmos)
                .build();

            Map<String, Object> updatedFields =
                underTest.removeSealedCMO(caseData, MIGRATION_ID, sealedCmo1.getId(), false);

            List<Element<HearingOrder>> expectedList = List.of(sealedCmo2);

            assertThat(updatedFields).extracting("sealedCMOs").isEqualTo(expectedList);
            assertThat(updatedFields).doesNotContainKey("ordersToBeSent");
        }

        @Test
        void shouldThrowExceptionIfCMONotFound() {
            CaseData caseData = CaseData.builder().id(1L).build();

            assertThatThrownBy(() -> underTest.removeSealedCMO(caseData, MIGRATION_ID, sealedCmo1.getId(), false))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format(
                    "Migration {id = %s, case reference = %s}, Sealed CMO not found, %s",
                    MIGRATION_ID, "1", sealedCmo1.getId()));
        }

        @Test
        void shouldThrowExceptionIfOrderToBeSentNotFound() {
            CaseData caseData = CaseData.builder().id(1L)
                .sealedCMOs(sealedCmos)
                .ordersToBeSent(List.of(sealedCmo2))
                .build();

            assertThatThrownBy(() -> underTest.removeSealedCMO(caseData, MIGRATION_ID, sealedCmo1.getId(), true))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format(
                    "Migration {id = %s, case reference = %s}, Order to be sent not found, %s",
                    MIGRATION_ID, "1", sealedCmo1.getId()));
        }
    }

    @Nested
    class ClearChangeOrganisationRequest {

        @Test
        void shouldClearChangeOrganisationRequestFields() {
            CaseDetails caseDetails = CaseDetails.builder()
                .data(new HashMap<>(Map.of("changeOrganisationRequestField", ChangeOrganisationRequest.builder()
                    .caseRoleId(DynamicList.builder()
                        .value(DynamicListElement.builder().code("TEST").build())
                        .build())
                    .build())))
                .build();
            underTest.clearChangeOrganisationRequest(caseDetails);
            assertThat(caseDetails.getData().get("changeOrganisationRequestField")).isNull();
        }

    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    class RemoveLocalAuthority {
        private final Element<LocalAuthority> localAuthority1 = element(LocalAuthority.builder().build());
        private final Element<LocalAuthority> localAuthority2 = element(LocalAuthority.builder().build());
        private final Element<LocalAuthority> localAuthorityToBeRemoved =
            element(LocalAuthority.builder().build());

        @Test
        void shouldRemoveLocalAuthority() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .localAuthorities(List.of(localAuthority1, localAuthority2, localAuthorityToBeRemoved))
                .build();

            Map<String, List<Element<LocalAuthority>>> updatedFields =
                underTest.removeElementFromLocalAuthorities(caseData, MIGRATION_ID, localAuthorityToBeRemoved.getId());

            assertThat(updatedFields).extracting("localAuthorities").asList()
                .containsExactly(localAuthority1, localAuthority2);
        }

        @Test
        void shouldRemoveLocalAuthorityIfOnlyOneExist() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .localAuthorities(List.of(localAuthorityToBeRemoved))
                .build();

            Map<String, List<Element<LocalAuthority>>> updatedFields =
                underTest.removeElementFromLocalAuthorities(caseData, MIGRATION_ID, localAuthorityToBeRemoved.getId());

            assertThat(updatedFields).extracting("localAuthorities").asList().isEmpty();
        }

        @Test
        void shouldThrowExceptionIfLocalAuthorityNotExist() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .localAuthorities(List.of(localAuthority1, localAuthority2))
                .build();

            assertThatThrownBy(() -> underTest.removeElementFromLocalAuthorities(caseData, MIGRATION_ID,
                localAuthorityToBeRemoved.getId()))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s}, invalid local authorities",
                    MIGRATION_ID, 1, localAuthorityToBeRemoved.getId().toString()));
        }
    }

    @Nested
    class SetCaseManagementLocation {

        @BeforeEach
        void beforeEach() {
            when(courtLookUpService.getCourtByCode("167")).thenReturn(Optional.of(Court.builder()
                .code("167")
                .name("Family Court sitting at Chelmsford")
                .regionId("5")
                .region("South East")
                .epimmsId("816875")
                .build()));
        }

        @Test
        void shouldSetCaseManagementLocationIfMismatched() {

            CaseData caseData = CaseData.builder()
                .id(1L)
                .court(Court.builder()
                    .name("Family Court sitting at Chelmsford")
                    .code("167")
                    .build())
                .caseManagementLocation(CaseLocation.builder()
                    .baseLocation("incorrectLocation")
                    .region("incorrectRegion")
                    .build())
                .build();

            Map<String, Object> updatedFields = underTest.setCaseManagementLocation(caseData, MIGRATION_ID);

            assertThat(updatedFields).extracting("caseManagementLocation")
                .isEqualTo(CaseLocation.builder()
                    .baseLocation("816875")
                    .region("5")
                    .build());
        }

        @Test
        void shouldLeaveCaseManagementAloneIfNoMismatch() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .court(Court.builder()
                    .name("Family Court sitting at Chelmsford")
                    .code("167")
                    .build())
                .caseManagementLocation(CaseLocation.builder()
                    .baseLocation("816875")
                    .region("5")
                    .build())
                .build();

            Map<String, Object> updatedFields = underTest.setCaseManagementLocation(caseData, MIGRATION_ID);

            assertThat(updatedFields).extracting("caseManagementLocation")
                .isEqualTo(CaseLocation.builder()
                    .baseLocation("816875")
                    .region("5")
                    .build());
        }

        @Test
        void shouldThrowExceptionIfNoCourtFound() {
            when(courtLookUpService.getCourtByCode("167")).thenReturn(Optional.empty());

            CaseData caseData = CaseData.builder()
                .id(1L)
                .court(Court.builder()
                    .name("Family Court sitting at Chelmsford")
                    .code("167")
                    .build())
                .caseManagementLocation(CaseLocation.builder()
                    .baseLocation("incorrectLocation")
                    .region("incorrectRegion")
                    .build())
                .build();

            assertThatThrownBy(() -> underTest.setCaseManagementLocation(caseData, MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage("Migration {id = test-migration, case reference = 1},"
                    + " could not find correct caseManagementLocation");
        }
    }

    @Nested
    class RemoveStringFromThresholdDetails {
        private final String testThresholdDetails = "\nBETWEEN\n\nNON-DESCRIPT BOROUGH COUNCIL\nApplicant\n-and-\n"
            + "\nJIM DAVIES\n1st Respondent\n-and-\n\nPETER PARKER (PUTATIVE FATHER)\n2nd Respondent\n-and-\n\nTIMOTHY"
            + "\t\n3rd Respondent\n\nFREDRICK (FRED) FREDERSON AND BOB BINS \n(By their Children’s Guardian)"
            + "\n3rd-5th Respondents\n\n___________________________________________\n\nTHRESHOLD DOCUMENT";

        private final String expectedThresholdDetails = "\nBETWEEN\n\nNON-DESCRIPT BOROUGH COUNCIL\nApplicant\n-and-\n"
            + "\nJIM DAVIES\n1st Respondent\n-and-\n\nPETER PARKER (PUTATIVE FATHER)\n2nd Respondent\n-and-\n\nTIMOTHY"
            + "\t\n3rd Respondent\n\n___________________________________________\n\nTHRESHOLD DOCUMENT";

        @Test
        void shouldRemoveSpecificStringFromThresholdDetails() {
            var thresholdDetailsStartIndex = 167;
            var thresholdDetailsEndIndex = 259;

            final Grounds expectedGrounds = Grounds.builder()
                .thresholdDetails(expectedThresholdDetails)
                .thresholdReason(List.of("noCare"))
                .build();

            final Grounds grounds = Grounds.builder()
                .thresholdDetails(testThresholdDetails)
                .thresholdReason(List.of("noCare"))
                .build();

            CaseData caseData = CaseData.builder()
                .id(1L)
                .grounds(grounds)
                .build();

            Map<String, Object> updatedGrounds = underTest.removeCharactersFromThresholdDetails(caseData, MIGRATION_ID,
                thresholdDetailsStartIndex, thresholdDetailsEndIndex, "");

            assertThat(updatedGrounds).extracting("grounds").isEqualTo(expectedGrounds);
        }

        @Test
        void shouldThrowExceptionIfNoThresholdDetailsOrOutOfLimit() {
            var thresholdDetailsStartIndex = 380;
            var thresholdDetailsEndIndex = 389;

            final Grounds grounds = Grounds.builder()
                .thresholdDetails(testThresholdDetails)
                .build();

            CaseData caseData = CaseData.builder()
                .id(1L)
                .grounds(grounds)
                .build();

            assertThatThrownBy(() -> underTest.removeCharactersFromThresholdDetails(caseData, MIGRATION_ID,
                thresholdDetailsStartIndex, thresholdDetailsEndIndex, ""))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s},"
                        + " threshold details is shorter than provided index",
                    MIGRATION_ID, 1));
        }

        @Test
        void shouldThrowExceptionIfBlankText() {
            var thresholdDetailsStartIndex = 8;
            var thresholdDetailsEndIndex = 9;

            final Grounds grounds = Grounds.builder()
                .thresholdDetails("\nBETWEEN\n\n            ")
                .build();

            CaseData caseData = CaseData.builder()
                .id(1L)
                .grounds(grounds)
                .build();

            assertThatThrownBy(() -> underTest.removeCharactersFromThresholdDetails(caseData, MIGRATION_ID,
                thresholdDetailsStartIndex, thresholdDetailsEndIndex, ""))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s}, "
                        + "threshold details does not contain provided text",
                    MIGRATION_ID, 1));
        }
    }

    @Nested
    class RemoveSocialWorkerTelephone {

        @Test
        void shouldRemoveSocialWorkerTelephone() {
            UUID childId = UUID.randomUUID();
            Child child = Child.builder()
                .party(ChildParty.builder()
                    .firstName("John")
                    .lastName("Smith")
                    .socialWorkerTelephoneNumber(Telephone.builder()
                        .telephoneNumber("00000000000")
                        .contactDirection("contact xyz")
                        .build())
                    .build())
                .build();

            Element<Child> unchangedChild = element(UUID.randomUUID(), Child.builder()
                .party(ChildParty.builder()
                    .firstName("Jack")
                    .lastName("Smith")
                    .build())
                .build());

            CaseData caseData = CaseData.builder()
                .id(1L)
                .children1(List.of(element(childId, child), unchangedChild))
                .build();

            // should have the same child object, just missing a telephone number
            Child updatedChild = child.toBuilder()
                .party(child.getParty().toBuilder()
                    .socialWorkerTelephoneNumber(child.getParty().getSocialWorkerTelephoneNumber().toBuilder()
                        .telephoneNumber(null)
                        .build())
                    .build())
                .build();

            Map<String, Object> response = underTest.removeSocialWorkerTelephone(caseData, MIGRATION_ID, childId);

            assertThat(response.get("children1")).asList()
                .containsExactly(element(childId, updatedChild), unchangedChild);
        }

        @Test
        void shouldThrowExceptionIfNoSocialWorkerTelephone() {
            UUID childId = UUID.randomUUID();
            Child child = Child.builder()
                .party(ChildParty.builder()
                    .firstName("John")
                    .lastName("Smith")
                    .socialWorkerTelephoneNumber(null)
                    .build())
                .build();

            CaseData caseData = CaseData.builder()
                .id(1L)
                .children1(List.of(element(childId, child)))
                .build();

            assertThatThrownBy(() -> underTest.removeSocialWorkerTelephone(caseData, MIGRATION_ID, childId))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s}, "
                        + "child did not have social worker telephone",
                    MIGRATION_ID, 1));
        }

        @Test
        void shouldThrowExceptionIfNoChildWithId() {
            UUID childId = UUID.randomUUID();
            UUID expectedId = UUID.randomUUID();
            Child child = Child.builder()
                .party(ChildParty.builder()
                    .firstName("John")
                    .lastName("Smith")
                    .socialWorkerTelephoneNumber(null)
                    .build())
                .build();

            CaseData caseData = CaseData.builder()
                .id(1L)
                .children1(List.of(element(childId, child)))
                .build();

            assertThatThrownBy(() -> underTest.removeSocialWorkerTelephone(caseData, MIGRATION_ID, expectedId))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s}, "
                        + "could not find child with UUID %s",
                    MIGRATION_ID, 1, expectedId));
        }
    }

    @Nested
    class ClearHearingOption {

        @Test
        void shouldClearHearingOption() {
            HashMap<String, Object> data = new HashMap<>();
            data.put("hearingOption", "EDIT_HEARING");
            CaseDetails caseDetails = CaseDetails.builder().data(data).build();

            underTest.clearHearingOption(caseDetails);

            assertThat(caseDetails.getData()).doesNotContainKey("hearingOption");
        }

        @Test
        void shouldDoNothingIfNoHearingOption() {
            HashMap<String, Object> data = new HashMap<>();
            CaseDetails caseDetails = CaseDetails.builder().data(data).build();

            assertThat(caseDetails.getData()).isEmpty();
        }
    }

    @Nested
    class MigrateCaseClosedDateToLatestFinalOrderApprovalDate {
        private static final LocalDateTime LATEST_APPROVAL_DATE_TIME = LocalDateTime.now();
        private static final LocalDate LATEST_APPROVAL_DATE = LATEST_APPROVAL_DATE_TIME.toLocalDate();
        private static final LocalDate ORIGINAL_CLOSE_CASE_DATE = LATEST_APPROVAL_DATE.minusYears(1);
        private static final CloseCase CLOSE_CASE_TAB_FIELD = CloseCase.builder()
            .date(ORIGINAL_CLOSE_CASE_DATE).build();

        @ParameterizedTest
        @EnumSource(value = State.class, names = {"OPEN", "SUBMITTED", "GATEKEEPING", "GATEKEEPING_LISTING",
            "CASE_MANAGEMENT", "DELETED", "RETURNED"})
        void shouldThrowExceptionIfCaseNotClosed(State state) {
            CaseData caseData = CaseData.builder().id(1L).state(state).build();

            assertThatThrownBy(() -> underTest.migrateCaseClosedDateToLatestFinalOrderApprovalDate(caseData,
                MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s} Case is not closed yet",
                    MIGRATION_ID, 1));
        }

        @Test
        void shouldThrowExceptionIfOrderCollectionIsNull() {
            CaseData caseData = CaseData.builder().id(1L).state(State.CLOSED).build();

            assertThatThrownBy(() -> underTest.migrateCaseClosedDateToLatestFinalOrderApprovalDate(caseData,
                MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s} Order collection is null/empty",
                    MIGRATION_ID, 1));
        }

        @Test
        void shouldThrowExceptionIfOrderCollectionIsEmpty() {
            CaseData caseData = CaseData.builder().id(1L).state(State.CLOSED).orderCollection(List.of()).build();

            assertThatThrownBy(() -> underTest.migrateCaseClosedDateToLatestFinalOrderApprovalDate(caseData,
                MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s} Order collection is null/empty",
                    MIGRATION_ID, 1));
        }

        @Test
        void shouldThrowExceptionIfFinalOrderNotFound() {
            CaseData caseData = CaseData.builder().id(1L).state(State.CLOSED)
                .orderCollection(List.of(
                        element(GeneratedOrder.builder()
                            .dateTimeIssued(LATEST_APPROVAL_DATE_TIME)
                            .markedFinal(YesNo.NO.getValue())
                            .build()),
                        element(GeneratedOrder.builder()
                            .type("Interim Blank order (C21)")
                            .build()),
                        element(GeneratedOrder.builder()
                            .type("Interim Care order")
                            .build()),
                        element(GeneratedOrder.builder()
                            .type("Interim Discharge of care order")
                            .build()),
                        element(GeneratedOrder.builder()
                            .type("Interim Supervision order")
                            .build()),
                        element(GeneratedOrder.builder()
                            .type("Interim testing order")
                            .build()),
                        element(GeneratedOrder.builder()
                            .type("Interim testing order")
                            .markedFinal(YES.getValue())
                            .build())
                    )
                ).build();

            assertThatThrownBy(() -> underTest.migrateCaseClosedDateToLatestFinalOrderApprovalDate(caseData,
                MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s} No final order found",
                    MIGRATION_ID, 1));
        }

        @ParameterizedTest
        @ValueSource(strings = {"Final Emergency protection order",
            "Interim Emergency protection order", "Final Blank order (C21)", "Final Care order",
            "Final Discharge of care order", "Final Supervision order", "Final testing order"})
        void shouldUpdateCloseDateIfOldVersionOfOrderFound(String orderType) {
            CaseData caseData = CaseData.builder().id(1L).state(State.CLOSED)
                .closeCaseTabField(CLOSE_CASE_TAB_FIELD)
                .orderCollection(List.of(
                    element(GeneratedOrder.builder()
                        .type(orderType)
                        .approvalDateTime(LATEST_APPROVAL_DATE_TIME)
                        .build()))
                ).build();

            assertCloseCaseDate(caseData, LATEST_APPROVAL_DATE, ORIGINAL_CLOSE_CASE_DATE);
        }

        @ParameterizedTest
        @ValueSource(strings = {"Final Emergency protection order",
            "Interim Emergency protection order", "Final Blank order (C21)", "Final Care order",
            "Final Discharge of care order", "Final Supervision order", "Final testing order", "Just an order"})
        void shouldUpdateCloseDateIfNewVersionOfFinalOrderFound(String orderType) {
            CaseData caseData = CaseData.builder().id(1L).state(State.CLOSED)
                .closeCaseTabField(CLOSE_CASE_TAB_FIELD)
                .orderCollection(List.of(
                    element(GeneratedOrder.builder()
                        .type(orderType)
                        .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(1))
                        .markedFinal(YES.getValue())
                        .approvalDateTime(LATEST_APPROVAL_DATE_TIME)
                        .build()))
                ).build();

            assertCloseCaseDate(caseData, LATEST_APPROVAL_DATE, ORIGINAL_CLOSE_CASE_DATE);
        }

        @Test
        void shouldUpdateCloseDateAsApprovalDateIfApprovalDateTimeIsNull() {
            CaseData caseData = CaseData.builder().id(1L).state(State.CLOSED)
                .closeCaseTabField(CLOSE_CASE_TAB_FIELD)
                .orderCollection(List.of(
                    element(GeneratedOrder.builder()
                        .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(1))
                        .markedFinal(YES.getValue())
                        .approvalDate(LATEST_APPROVAL_DATE)
                        .approvalDateTime(null)
                        .build()))
                ).build();

            assertCloseCaseDate(caseData, LATEST_APPROVAL_DATE, ORIGINAL_CLOSE_CASE_DATE);
        }

        @Test
        void shouldUpdateCloseDateAsApprovalDateTimeIfApprovalDateIsNull() {
            CaseData caseData = CaseData.builder().id(1L).state(State.CLOSED)
                .closeCaseTabField(CLOSE_CASE_TAB_FIELD)
                .orderCollection(List.of(
                    element(GeneratedOrder.builder()
                        .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(1))
                        .markedFinal(YES.getValue())
                        .approvalDate(null)
                        .approvalDateTime(LATEST_APPROVAL_DATE_TIME)
                        .build()))
                ).build();

            assertCloseCaseDate(caseData, LATEST_APPROVAL_DATE, ORIGINAL_CLOSE_CASE_DATE);
        }

        @Test
        void shouldUpdateCloseDateIfApprovalDateIsTheLatestDate() {
            CaseData caseData = CaseData.builder().id(1L).state(State.CLOSED)
                .closeCaseTabField(CLOSE_CASE_TAB_FIELD)
                .orderCollection(List.of(
                    element(GeneratedOrder.builder()
                        .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(2))
                        .markedFinal(YES.getValue())
                        .approvalDate(LATEST_APPROVAL_DATE)
                        .approvalDateTime(LATEST_APPROVAL_DATE_TIME.minusDays(1))
                        .build()))
                ).build();

            assertCloseCaseDate(caseData, LATEST_APPROVAL_DATE, ORIGINAL_CLOSE_CASE_DATE);
        }

        @Test
        void shouldUpdateCloseDateIfApprovalDateTimeIsTheLatestDate() {
            CaseData caseData = CaseData.builder().id(1L).state(State.CLOSED)
                .closeCaseTabField(CLOSE_CASE_TAB_FIELD)
                .orderCollection(List.of(
                    element(GeneratedOrder.builder()
                        .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(2))
                        .markedFinal(YES.getValue())
                        .approvalDate(LATEST_APPROVAL_DATE.minusDays(1))
                        .approvalDateTime(LATEST_APPROVAL_DATE_TIME)
                        .build()))
                ).build();

            assertCloseCaseDate(caseData, LATEST_APPROVAL_DATE, ORIGINAL_CLOSE_CASE_DATE);
        }

        @Test
        void shouldUpdateCloseDateAsLatestApprovalDateIfMultipleFinalOrderExist() {
            CaseData caseData = CaseData.builder().id(1L).state(State.CLOSED)
                .closeCaseTabField(CLOSE_CASE_TAB_FIELD)
                .orderCollection(List.of(
                        // not final order
                        element(GeneratedOrder.builder()
                            .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(10))
                            .markedFinal(YesNo.NO.getValue())
                            .approvalDate(LATEST_APPROVAL_DATE)
                            .build()),
                        element(GeneratedOrder.builder()
                            .type("Interim Care order")
                            .approvalDateTime(LATEST_APPROVAL_DATE_TIME)
                            .build()),

                        // no approval date
                        element(GeneratedOrder.builder()
                            .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(10))
                            .markedFinal(YES.getValue())
                            .approvalDate(null)
                            .approvalDateTime(null)
                            .build()),

                        // approved final orders
                        element(GeneratedOrder.builder()
                            .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(10))
                            .markedFinal(YES.getValue())
                            .approvalDateTime(LATEST_APPROVAL_DATE_TIME.minusDays(1))
                            .build()),
                        element(GeneratedOrder.builder()
                            .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(10))
                            .markedFinal(YES.getValue())
                            .approvalDate(LATEST_APPROVAL_DATE.minusDays(2))
                            .build()),
                        element(GeneratedOrder.builder()
                            .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(10))
                            .markedFinal(YES.getValue())
                            .approvalDateTime(LATEST_APPROVAL_DATE_TIME.minusDays(3))
                            .build()),
                        element(GeneratedOrder.builder()
                            .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(10))
                            .markedFinal(YES.getValue())
                            .approvalDate(LATEST_APPROVAL_DATE.minusDays(4))
                            .build()),
                        element(GeneratedOrder.builder()
                            .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(10))
                            .markedFinal(YES.getValue())
                            .build()),
                        element(GeneratedOrder.builder()
                            .type("Final Care order")
                            .approvalDateTime(LATEST_APPROVAL_DATE_TIME.minusDays(5))
                            .build())
                    )
                ).build();

            assertCloseCaseDate(caseData, LATEST_APPROVAL_DATE.minusDays(1), ORIGINAL_CLOSE_CASE_DATE);
        }

        @Test
        void shouldOnlyUpdateCloseDateAndKeepDeprecatedFieldUnchanged() {
            CloseCase closeCase = CLOSE_CASE_TAB_FIELD.toBuilder()
                .details("details")
                .fullReason("fullReason")
                .partialReason("partialReason")
                .showFullReason("showFullReason")
                .build();
            CaseData caseData = CaseData.builder().id(1L).state(State.CLOSED)
                .closeCaseTabField(closeCase)
                .orderCollection(List.of(
                    element(GeneratedOrder.builder()
                        .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(1))
                        .markedFinal(YES.getValue())
                        .approvalDate(null)
                        .approvalDateTime(LATEST_APPROVAL_DATE_TIME)
                        .build()))
                ).build();

            Map<String, Object> actual =
                underTest.migrateCaseClosedDateToLatestFinalOrderApprovalDate(caseData, MIGRATION_ID);

            assertThat(actual)
                .isEqualTo(Map.of("closeCaseTabField", closeCase.toBuilder()
                    .date(LATEST_APPROVAL_DATE)
                    .dateBackup(ORIGINAL_CLOSE_CASE_DATE)
                    .build()));
        }

        @Test
        void shouldRollbackCloseCaseTabFieldMigration() {
            CaseData caseData = CaseData.builder()
                .id(1L).state(State.CLOSED)
                .closeCaseTabField(CloseCase.builder()
                    .date(LATEST_APPROVAL_DATE)
                    .dateBackup(ORIGINAL_CLOSE_CASE_DATE)
                    .build())
                .build();

            Map<String, Object> actual = underTest.rollbackCloseCaseTabFieldMigration(caseData, MIGRATION_ID);

            assertThat(actual).isEqualTo(Map.of("closeCaseTabField", CloseCase.builder()
                .date(ORIGINAL_CLOSE_CASE_DATE)
                .build()));
        }

        @Test
        void shouldNotUpdateBackupFieldIfNotEmpty() {
            CaseData caseData = CaseData.builder().id(1L).state(State.CLOSED)
                .closeCaseTabField(CloseCase.builder()
                    .date(LATEST_APPROVAL_DATE)
                    .dateBackup(ORIGINAL_CLOSE_CASE_DATE)
                    .build())
                .orderCollection(List.of(
                    element(GeneratedOrder.builder()
                        .dateTimeIssued(LATEST_APPROVAL_DATE_TIME.minusDays(10))
                        .markedFinal(YES.getValue())
                        .approvalDateTime(LATEST_APPROVAL_DATE_TIME)
                        .build())))
                .build();

            assertCloseCaseDate(caseData, LATEST_APPROVAL_DATE, ORIGINAL_CLOSE_CASE_DATE);
        }

        @Test
        void shouldThrowExceptionIfCloseCaseTabFieldNotFound() {
            CaseData caseData = CaseData.builder().id(1L).build();

            assertThatThrownBy(() -> underTest.rollbackCloseCaseTabFieldMigration(caseData,
                MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s} closeCaseField is null",
                    MIGRATION_ID, 1));
        }

        @Test
        void shouldClearCloseCaseTabBackupField() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .closeCaseTabField(CloseCase.builder()
                    .date(LATEST_APPROVAL_DATE)
                    .dateBackup(ORIGINAL_CLOSE_CASE_DATE)
                    .build())
                .build();

            Map<String, Object> actual = underTest.clearCloseCaseTabBackupField(caseData);

            assertThat(actual).isEqualTo(Map.of("closeCaseTabField", CloseCase.builder()
                .date(LATEST_APPROVAL_DATE).build()));
        }

        private void assertCloseCaseDate(CaseData caseData, LocalDate expectedCloseDate, LocalDate expectedBackupDate) {
            Map<String, Object> actual =
                underTest.migrateCaseClosedDateToLatestFinalOrderApprovalDate(caseData, MIGRATION_ID);

            assertThat(actual)
                .isEqualTo(Map.of("closeCaseTabField", CloseCase.builder()
                    .date(expectedCloseDate)
                    .dateBackup(expectedBackupDate)
                    .build()));
        }

        @Test
        void shouldReplaceUnknownAllocatedJudgeOtherTitleAsJudge() {

            CaseData caseData = CaseData.builder()
                .allocatedJudge(Judge.builder()
                    .judgeTitle(JudgeOrMagistrateTitle.OTHER)
                    .otherTitle("Unknown")
                    .judgeFullName("Random Title Here John Smith")
                    .build())
                .build();

            Judge expected = Judge.builder()
                .judgeTitle(JudgeOrMagistrateTitle.OTHER)
                .otherTitle("Judge")
                .judgeFullName("Random Title Here John Smith")
                .build();

            Map<String, Object> actual = underTest.migrateCaseRemoveUnknownAllocatedJudgeTitle(caseData, MIGRATION_ID);

            assertThat(actual).isEqualTo(Map.of("allocatedJudge", expected));
        }


        private static Stream<String> allJudgeTitlesStream() {
            return JudicialUserProfile.TITLES.stream();
        }

        @ParameterizedTest
        @MethodSource("allJudgeTitlesStream")
        void shouldReplaceUnknownAllocatedJudgeOtherTitleWithJudgeTitleEnum(String otherTitle) {

            CaseData caseData = CaseData.builder()
                .allocatedJudge(Judge.builder()
                    .judgeTitle(JudgeOrMagistrateTitle.OTHER)
                    .otherTitle("Unknown")
                    .judgeFullName(otherTitle + " John Smith")
                    .build())
                .build();

            Map<String, Object> actual = underTest.migrateCaseRemoveUnknownAllocatedJudgeTitle(caseData, MIGRATION_ID);

            Judge expected = Judge.builder()
                .judgeTitle(JudgeOrMagistrateTitle.OTHER)
                .judgeFullName(otherTitle + " John Smith")
                .otherTitle(otherTitle)
                .build();

            assertThat(actual).isEqualTo(Map.of("allocatedJudge", expected));
        }


        @Test
        void shouldThrowExceptionWhenAllocationJudgeOtherTitleIsNotUknownAndSomethingElse() {
            CaseData caseData = CaseData.builder()
                .allocatedJudge(Judge.builder()
                    .judgeTitle(JudgeOrMagistrateTitle.OTHER)
                    .otherTitle("Test")
                    .judgeFullName("Random Title Here John Smith")
                    .build())
                .build();

            assertThatThrownBy(() -> underTest.migrateCaseRemoveUnknownAllocatedJudgeTitle(caseData, MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s} otherTitle is %s",
                    MIGRATION_ID, caseData.getId(), caseData.getAllocatedJudge().getOtherTitle()));
        }
    }

    @Nested
    class MigratingHearingDetails {
        private final UUID otherHearingBookingId = UUID.randomUUID();
        private final UUID otherHearingBookingId2 = UUID.randomUUID();
        private final UUID cancelledHearingBookingId = UUID.randomUUID();
        private final UUID cancelledHearingBookingId2 = UUID.randomUUID();

        @Test
        void shouldSetTypeToFurtherCaseManagementWhenTypeDetailsMatchFurtherCaseManagementJudgmentOfHearing() {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(OTHER)
                .typeDetails("directions Judgment")
                .build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(bookings)
                .build();

            Map<String, Object> updates = underTest.migrateHearingType(caseData);

            List<Element<HearingBooking>> expected = new ArrayList<>();
            expected.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails("directions Judgment")
                .build()));

            assertThat(updates).containsEntry("hearingDetails", expected);
        }


        @Test
        void shouldReturnEmptyMapWhenNoHearingDetailsPresent() {
            CaseData caseData = CaseData.builder()
                .build();
            Map<String, Object> updates = underTest.migrateHearingType(caseData);
            assertThat(updates).isEmpty();
        }


        @Test
        void shouldSetTypeToAccelaratedDichargeOfCareWhenTypeDetailsMatchFullHearingAndAccelaratedDichargeOfCare() {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(OTHER)
                .typeDetails("Threshold Discharge")
                .build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(bookings)
                .build();

            Map<String, Object> updates = underTest.migrateHearingType(caseData);

            List<Element<HearingBooking>> expected = new ArrayList<>();
            expected.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(ACCELERATED_DISCHARGE_OF_CARE)
                .typeDetails("Threshold Discharge")
                .build()));

            assertThat(updates).containsEntry("hearingDetails", expected);
        }

        @Test
        void shouldSetTypeToFurtherCaseManagementWhenTypeDetailsDontMatch() {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(OTHER)
                .typeDetails("TEST")
                .build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(bookings)
                .build();

            Map<String, Object> updates = underTest.migrateHearingType(caseData);

            List<Element<HearingBooking>> expected = new ArrayList<>();
            expected.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails("TEST")
                .build()));

            assertThat(updates).containsEntry("hearingDetails", expected);
        }

        @Test
        void shouldMigrateCancelledHearingTypeOfTypeOther() {
            List<Element<HearingBooking>> cancelledBookings = new ArrayList<>();
            cancelledBookings.add(element(cancelledHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails("directions judgement")
                .build()));
            cancelledBookings.add(element(cancelledHearingBookingId2, HearingBooking.builder()
                .type(OTHER)
                .typeDetails("TEST")
                .build()));

            List<Element<HearingBooking>> hearingBookings = new ArrayList<>();
            hearingBookings.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails("directions judgement")
                .build()));
            hearingBookings.add(element(otherHearingBookingId2, HearingBooking.builder()
                .type(OTHER)
                .typeDetails("TEST")
                .build()));

            List<Element<HearingBooking>> expectedHearingDetails = new ArrayList<>();
            expectedHearingDetails.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails("directions judgement")
                .build()));
            expectedHearingDetails.add(element(otherHearingBookingId2, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails("TEST")
                .build()));

            List<Element<HearingBooking>> expectedCancelledHearingDetails = new ArrayList<>();
            expectedCancelledHearingDetails.add(element(cancelledHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails("directions judgement")
                .build()));
            expectedCancelledHearingDetails.add(element(cancelledHearingBookingId2, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails("TEST")
                .build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(hearingBookings)
                .cancelledHearingDetails(cancelledBookings)
                .build();

            Map<String, Object> updates = underTest.migrateHearingType(caseData);

            assertThat(updates).containsEntry("hearingDetails", expectedHearingDetails);
            assertThat(updates).containsEntry("cancelledHearingDetails", expectedCancelledHearingDetails);
        }

        static Stream<Arguments> hearingTypeInputProvider() {
            return Stream.of(
                Arguments.of("Review", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Urgent Hearing", CASE_MANAGEMENT),
                Arguments.of("Pre-Trial Review", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Review Hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Pre Trial Review", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Judgment", JUDGMENT_AFTER_HEARING),
                Arguments.of("Urgent", CASE_MANAGEMENT),
                Arguments.of("Hearing", CASE_MANAGEMENT),
                Arguments.of("Non-compliance Hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Recovery Order", CASE_MANAGEMENT),
                Arguments.of("Compliance Hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("GROUND RULES HEARING", FURTHER_CASE_MANAGEMENT),
                Arguments.of("NLR", FAMILY_DRUG_ALCOHOL_COURT),
                Arguments.of("Non Compliance Hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("NON COMPLIANCE", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Non-compliance", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Secure accommodation", CASE_MANAGEMENT),
                Arguments.of("secure accommodation order", CASE_MANAGEMENT),
                Arguments.of("DIRECTION HEARING", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Pre-trial Review Hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Pre hearing review", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Pre-hearing Review", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Neutral Evaluation Hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Mention", FURTHER_CASE_MANAGEMENT),
                Arguments.of("DOLs", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Re W Hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("SECURE ACCOMMODATION HEARING", CASE_MANAGEMENT),
                Arguments.of("Handing down judgment", JUDGMENT_AFTER_HEARING),
                Arguments.of("Appeal", FINAL),
                Arguments.of("DOLS Review", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Handing down of Judgment", JUDGMENT_AFTER_HEARING),
                Arguments.of("Direction", FURTHER_CASE_MANAGEMENT),
                Arguments.of("ISO", CASE_MANAGEMENT),
                Arguments.of("compliance", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Urgent Preliminary Hearing", CASE_MANAGEMENT),
                Arguments.of("Initial Hearing", CASE_MANAGEMENT),
                Arguments.of("Further Hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("PHR", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Mention Hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Capacity Hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("submissions", FINAL),
                Arguments.of("Police disclosure", FURTHER_CASE_MANAGEMENT),
                Arguments.of("LAWYER REVIEW", FAMILY_DRUG_ALCOHOL_COURT),
                Arguments.of("Default Notice", FAMILY_DRUG_ALCOHOL_COURT),
                Arguments.of("dirs", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Judgment Hearing", JUDGMENT_AFTER_HEARING),
                Arguments.of("ground rules", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Non Lawyer Review hearing", FAMILY_DRUG_ALCOHOL_COURT),
                Arguments.of("Contest", FINAL),
                Arguments.of("DOLS HEARING", FURTHER_CASE_MANAGEMENT),
                Arguments.of("FCMH", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Police Disclosure Hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Non Lawyer Review", FAMILY_DRUG_ALCOHOL_COURT),
                Arguments.of("Pre Trial hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("ISO/CMH", CASE_MANAGEMENT),
                Arguments.of("Information hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Non-compliance referral", FURTHER_CASE_MANAGEMENT),
                Arguments.of("DOLS Review hearing", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Separation hearing", FINAL),
                Arguments.of("Secure Accommodation Order hearing", CASE_MANAGEMENT),
                Arguments.of("Recovery Order hearing", CASE_MANAGEMENT),
                Arguments.of("Recovery", CASE_MANAGEMENT),
                Arguments.of("Secure Accomodation", CASE_MANAGEMENT),
                Arguments.of("Urgent CMH", CASE_MANAGEMENT),
                Arguments.of("Part Heard Hearing", FINAL),
                Arguments.of("NEH", FURTHER_CASE_MANAGEMENT),
                Arguments.of("PART HEARD", FINAL),
                Arguments.of("Contact hearing", FINAL),
                Arguments.of("DOL", FURTHER_CASE_MANAGEMENT),
                Arguments.of("Designation hearing", FURTHER_CASE_MANAGEMENT)
            );
        }

        @ParameterizedTest
        @MethodSource("hearingTypeInputProvider")
        void migrateHearingTypeDetailsAsExpected(String hearingTypeDetail, HearingType expectedHearingType) {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(OTHER)
                .typeDetails(hearingTypeDetail)
                .build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(bookings)
                .build();

            Map<String, Object> updates = underTest.migrateHearingType(caseData);

            List<Element<HearingBooking>> expected = new ArrayList<>();
            expected.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(expectedHearingType)
                .typeDetails(hearingTypeDetail)
                .build()));

            assertThat(updates).containsEntry("hearingDetails", expected);
        }
    }

    @Nested
    class RollbackHearingDetails {
        private final UUID otherHearingBookingId = UUID.randomUUID();
        private final UUID otherHearingBookingId2 = UUID.randomUUID();
        private final UUID cancelledHearingBookingId = UUID.randomUUID();
        private final UUID cancelledHearingBookingId2 = UUID.randomUUID();

        @Test
        void shouldSetTypeToOtherWhenTypeIsFurtherCaseManagement() {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails("directions Judgment")
                .build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(bookings)
                .build();

            Map<String, Object> updates = underTest.rollbackHearingType(caseData);

            List<Element<HearingBooking>> expected = new ArrayList<>();
            expected.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(OTHER)
                .typeDetails("directions Judgment")
                .build()));

            assertThat(updates).containsEntry("hearingDetails", expected);
        }

        @Test
        void shouldReturnEmptyMapWhenNoHearingDetailsPresent() {
            CaseData caseData = CaseData.builder()
                .build();
            Map<String, Object> updates = underTest.rollbackHearingType(caseData);
            assertThat(updates).isEmpty();
        }

        @Test
        void shouldSetTypeToOtherWhenTypeIsNull() {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(null)
                .typeDetails("directions Judgment")
                .build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(bookings)
                .build();

            Map<String, Object> updates = underTest.rollbackHearingType(caseData);

            List<Element<HearingBooking>> expected = new ArrayList<>();
            expected.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(OTHER)
                .typeDetails("directions Judgment")
                .build()));

            assertThat(updates).containsEntry("hearingDetails", expected);
        }

        @Test
        void shouldNotUpdateHearingTypeToOtherWhenTypeIsFutherCaseManagmentTypeDetailsIsNull() {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails(null)
                .build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(bookings)
                .build();

            Map<String, Object> updates = underTest.rollbackHearingType(caseData);

            List<Element<HearingBooking>> expected = new ArrayList<>();
            expected.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails(null)
                .build()));

            assertThat(updates).containsEntry("hearingDetails", expected);
        }

        @Test
        void shouldNotUpdateHearingTypeToOtherWhenTypeIsFutherCaseManagmentTypeDetailsIsEmpty() {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails("")
                .build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(bookings)
                .build();

            Map<String, Object> updates = underTest.rollbackHearingType(caseData);

            List<Element<HearingBooking>> expected = new ArrayList<>();
            expected.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .typeDetails("")
                .build()));

            assertThat(updates).containsEntry("hearingDetails", expected);
        }

        @Test
        void shouldRollbackCancelledHearingBooking() {
            List<Element<HearingBooking>> cancelledBookings = new ArrayList<>();
            cancelledBookings.add(element(cancelledHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .build()));
            cancelledBookings.add(element(cancelledHearingBookingId2, HearingBooking.builder()
                .type(OTHER)
                .typeDetails("TEST")
                .build()));

            List<Element<HearingBooking>> hearingBookings = new ArrayList<>();
            hearingBookings.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .build()));
            hearingBookings.add(element(otherHearingBookingId2, HearingBooking.builder()
                .type(OTHER)
                .typeDetails("TEST")
                .build()));

            List<Element<HearingBooking>> expectedHearingDetails = new ArrayList<>();
            expectedHearingDetails.add(element(otherHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .build()));
            expectedHearingDetails.add(element(otherHearingBookingId2, HearingBooking.builder()
                .type(OTHER)
                .typeDetails("TEST")
                .build()));

            List<Element<HearingBooking>> expectedCancelledHearingDetails = new ArrayList<>();
            expectedCancelledHearingDetails.add(element(cancelledHearingBookingId, HearingBooking.builder()
                .type(FURTHER_CASE_MANAGEMENT)
                .build()));
            expectedCancelledHearingDetails.add(element(cancelledHearingBookingId2, HearingBooking.builder()
                .type(OTHER)
                .typeDetails("TEST")
                .build()));

            CaseData caseData = CaseData.builder()
                .hearingDetails(hearingBookings)
                .cancelledHearingDetails(cancelledBookings)
                .build();

            Map<String, Object> updates = underTest.rollbackHearingType(caseData);

            assertThat(updates).containsEntry("hearingDetails", expectedHearingDetails);
            assertThat(updates).containsEntry("cancelledHearingDetails", expectedCancelledHearingDetails);
        }
    }

    @Nested
    class UpdatingCancelledHearingDetailsType {
        private final UUID cancelledHearingBookingId = UUID.randomUUID();

        @Test
        void shouldSetTypeToEmergencyProtectionOrdertWhenTypeDetailsMatchEPO() {
            List<Element<HearingBooking>> bookings = new ArrayList<>();
            bookings.add(element(cancelledHearingBookingId, HearingBooking.builder()
                .type(OTHER)
                .typeDetails("EPO")
                .build()));

            CaseData caseData = CaseData.builder()
                .cancelledHearingDetails(bookings)
                .build();

            Map<String, Object> updates = underTest.updateCancelledHearingDetailsType(caseData, MIGRATION_ID);

            List<Element<HearingBooking>> expected = new ArrayList<>();
            expected.add(element(cancelledHearingBookingId, HearingBooking.builder()
                .type(EMERGENCY_PROTECTION_ORDER)
                .typeDetails("EPO")
                .build()));

            assertThat(updates).containsEntry("cancelledHearingDetails", expected);
        }

        @Test
        void shouldThrowAErrorWhenNoCancelledHearingDetailsPresent() {
            CaseData caseData = CaseData.builder().build();

            assertThrows(AssertionError.class, () ->
                underTest.updateCancelledHearingDetailsType(caseData, MIGRATION_ID));
        }
    }

    @Nested
    class RemoveSubmittedC1Document {
        private static final SubmittedC1WithSupplementBundle SUBMITTED_C1_WITH_SUPPLEMENT_BUNDLE =
            SubmittedC1WithSupplementBundle.builder()
                .document(mock(DocumentReference.class))
                .urgencyTimeFrameType(mock(UrgencyTimeFrameType.class))
                .supportingEvidenceBundle(wrapElementsWithUUIDs(mock(SupportingEvidenceBundle.class)))
                .supplementsBundle(wrapElementsWithUUIDs(mock(Supplement.class)))
                .clearSubmittedC1WithSupplement("clearSubmittedC1WithSupplement")
                .isDocumentUploaded("isDocumentUploaded")
                .build();

        @Test
        void testShouldRemoveDocument() {
            SubmittedC1WithSupplementBundle expected = SUBMITTED_C1_WITH_SUPPLEMENT_BUNDLE.toBuilder()
                .document(null)
                .build();

            CaseData caseData = CaseData.builder()
                .submittedC1WithSupplement(SUBMITTED_C1_WITH_SUPPLEMENT_BUNDLE)
                .build();

            Map<String, Object> actual = underTest.removeSubmittedC1Document(caseData, MIGRATION_ID);

            assertThat(actual).extracting("submittedC1WithSupplement").isEqualTo(expected);
        }


        @Test
        void shouldReturnErrorIfSubmittedC1NotFound() {
            CaseData caseData = CaseData.builder().build();
            assertThrows(AssertionError.class, () -> underTest.removeSubmittedC1Document(caseData, MIGRATION_ID));
        }

        @Test
        @SuppressWarnings("deprecation")
        void shouldRemoveNamesFromProceedings() {
            final UUID otherProceeding1 = UUID.randomUUID();
            final UUID otherProceeding2 = UUID.randomUUID();

            List<Element<Proceeding>> otherProceedings = new ArrayList<>();
            otherProceedings.add(element(otherProceeding1, Proceeding.builder().ended("yes").children("Bob").build()));
            otherProceedings.add(element(otherProceeding2, Proceeding.builder().started("no").children("Jim").build()));

            Proceeding proceeding = Proceeding.builder()
                .additionalProceedings(otherProceedings)
                .children("Amy")
                .build();

            List<Element<Proceeding>> expectedOtherProceedings = new ArrayList<>();
            expectedOtherProceedings.add(element(otherProceeding1, Proceeding.builder().ended("yes").build()));
            expectedOtherProceedings.add(element(otherProceeding2, Proceeding.builder().started("no").build()));

            Proceeding expectedProceeding = Proceeding.builder()
                .additionalProceedings(expectedOtherProceedings)
                .build();

            CaseData caseData = CaseData.builder().proceeding(proceeding).build();

            Map<String, Object> actual = underTest.removeNamesFromOtherProceedings(caseData, MIGRATION_ID);

            assertThat(actual).extracting("proceeding").isEqualTo(expectedProceeding);
        }

        @Test
        void shouldThrowExceptionWhenNullProceedings() {
            CaseData caseData = CaseData.builder().build();
            assertThrows(AssertionError.class, () -> underTest.removeNamesFromOtherProceedings(caseData, MIGRATION_ID));
        }
    }

    @Nested
    class RemoveRespondentTelephone {

        @Test
        void shouldRemoveRespondentTelephone() {
            UUID respondentId = UUID.randomUUID();
            Respondent respondent = Respondent.builder()
                .party(RespondentParty.builder()
                    .firstName("John")
                    .lastName("Smith")
                    .telephoneNumber(Telephone.builder()
                        .telephoneNumber("00000000000 - test")
                        .build())
                    .build())
                .build();

            Element<Respondent> unchangedRespondent = element(UUID.randomUUID(), Respondent.builder()
                .party(RespondentParty.builder()
                    .firstName("Jack")
                    .lastName("Smith")
                    .build())
                .build());

            CaseData caseData = CaseData.builder()
                .id(1L)
                .respondents1(List.of(element(respondentId, respondent), unchangedRespondent))
                .build();

            // should have the same child object, just missing a telephone number
            Respondent updatedRespondent = respondent.toBuilder()
                .party(respondent.getParty().toBuilder()
                    .telephoneNumber(respondent.getParty().getTelephoneNumber().toBuilder()
                        .telephoneNumber(null)
                        .build())
                    .build())
                .build();

            Map<String, Object> response = underTest.removeRespondentTelephoneNumber(caseData, respondentId,
                MIGRATION_ID);

            assertThat(response.get("respondents1")).asList()
                .containsExactly(element(respondentId, updatedRespondent), unchangedRespondent);
        }

        @Test
        void shouldThrowExceptionIfNoTelephoneNumber() {
            UUID respondentId = UUID.randomUUID();
            Respondent respondent = Respondent.builder()
                .party(RespondentParty.builder()
                    .firstName("John")
                    .lastName("Smith")
                    .telephoneNumber(null)
                    .build())
                .build();

            CaseData caseData = CaseData.builder()
                .id(1L)
                .respondents1(List.of(element(respondentId, respondent)))
                .build();

            assertThatThrownBy(() -> underTest.removeRespondentTelephoneNumber(caseData, respondentId, MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s}, "
                        + "respondent did not have telephone number",
                    MIGRATION_ID, 1));
        }

        @Test
        void shouldThrowExceptionIfNoRespondentWithMatchingId() {
            UUID respondentId = UUID.randomUUID();
            UUID expectedId = UUID.randomUUID();
            Respondent respondent = Respondent.builder()
                .party(RespondentParty.builder()
                    .firstName("John")
                    .lastName("Smith")
                    .telephoneNumber(null)
                    .build())
                .build();

            CaseData caseData = CaseData.builder()
                .id(1L)
                .respondents1(List.of(element(respondentId, respondent)))
                .build();

            assertThatThrownBy(() -> underTest.removeRespondentTelephoneNumber(caseData, expectedId, MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s, case reference = %s}, "
                        + "could not find respondent with UUID %s",
                    MIGRATION_ID, 1, expectedId));
        }
    }

    @Nested
    class RemoveRespondentsAwareReason {

        @Test
        void shouldRemoveRespondentsAwareReason() {
            Hearing hearing = Hearing.builder()
                .respondentsAwareReason("Before text.")
                .reason("Reason text.")
                .build();

            Hearing expectedHearing = Hearing.builder()
                .reason("Reason text.")
                .build();

            CaseData caseData = CaseData.builder().id(1L).hearing(hearing).build();

            Map<String, Object> result = underTest.removeRespondentsAwareReason(caseData, MIGRATION_ID);

            assertThat(result).extracting("hearing").isEqualTo(expectedHearing);
        }

        @Test
        void shouldThrowExceptionWhenHearingEmpty() {
            CaseData caseData = CaseData.builder().id(1L).build();

            assertThatThrownBy(() -> underTest.removeRespondentsAwareReason(caseData, MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s}, hearing not found", MIGRATION_ID));
        }
    }

    @Nested
    class RemoveEPOAddress {
        @Test
        void shouldRemoveAddressFieldOnly() {
            Orders orders = Orders.builder()
                .address(testAddress())
                .orderType(List.of(OrderType.CHILD_RECOVERY_ORDER, OrderType.EMERGENCY_PROTECTION_ORDER))
                .court("court")
                .directions("direction")
                .childAssessmentOrderContactDirections("childAssessmentOrderContactDirections")
                .directionDetails("directionDetails")
                .epoType(EPOType.PREVENT_REMOVAL)
                .childRecoveryOrderDirectionsAppliedFor("childRecoveryOrderDirectionsAppliedFor")
                .emergencyProtectionOrderDetails("emergencyProtectionOrderDetails")
                .otherOrder("otherOrder")
                .build();

            CaseData caseData = CaseData.builder().id(1L).orders(orders).build();

            assertThat(underTest.removeAddressFromEPO(caseData, MIGRATION_ID))
                .extracting("orders")
                .isEqualTo(orders.toBuilder().address(null).build());
        }

        @Test
        void shouldValidateCaseIsEPO() {
            Orders orders = Orders.builder()
                .address(testAddress())
                .orderType(List.of(OrderType.CHILD_RECOVERY_ORDER))
                .court("court")
                .directions("direction")
                .childAssessmentOrderContactDirections("childAssessmentOrderContactDirections")
                .directionDetails("directionDetails")
                .epoType(EPOType.PREVENT_REMOVAL)
                .childRecoveryOrderDirectionsAppliedFor("childRecoveryOrderDirectionsAppliedFor")
                .emergencyProtectionOrderDetails("emergencyProtectionOrderDetails")
                .otherOrder("otherOrder")
                .build();

            CaseData caseData = CaseData.builder().id(1L).orders(orders).build();

            assertThatThrownBy(() -> underTest.removeAddressFromEPO(caseData, MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s}, this is not an EPO", MIGRATION_ID));
        }
    }

    @Nested
    class OtherProceeding {

        @SuppressWarnings("deprecation")
        private static final Proceeding FIRST_PROCEEDING = Proceeding.builder()
            .onGoingProceeding("Yes")
            .proceedingStatus(ProceedingStatus.ONGOING)
            .started("first")
            .build();
        private static final List<Element<Proceeding>> OTHER_PROCEEDINGS = wrapElementsWithUUIDs(
            Proceeding.builder().proceedingStatus(ProceedingStatus.ONGOING).started("additional 1").build(),
            Proceeding.builder().proceedingStatus(ProceedingStatus.PREVIOUS).started("additional 2").build()
        );

        @Test
        @SuppressWarnings({"unchecked", "deprecation"})
        void shouldMigrateOtherProceeding() {
            Proceeding oldProceeding = FIRST_PROCEEDING.toBuilder().additionalProceedings(OTHER_PROCEEDINGS).build();
            CaseData caseData = CaseData.builder()
                .id(1L)
                .proceeding(oldProceeding)
                .build();

            Map<String,Object> caseDetailMap = new HashMap<>();
            caseDetailMap.put("proceeding", oldProceeding);

            CaseDetails caseDetails = CaseDetails.builder().data(caseDetailMap).build();
            underTest.migrateOtherProceedings(caseDetails, caseData, MIGRATION_ID);

            assertThat(caseDetailMap).containsKey("proceeding").containsKey("proceedings");

            List<Element<Proceeding>> migratedProceeding =
                (List<Element<Proceeding>>) caseDetailMap.get("proceedings");

            assertThat(migratedProceeding).hasSize(3);
            assertThat(migratedProceeding.get(0).getValue()).isEqualTo(FIRST_PROCEEDING);
            assertThat(List.of(migratedProceeding.get(1), migratedProceeding.get(2))).isEqualTo(OTHER_PROCEEDINGS);
        }

        @Test
        @SuppressWarnings({"unchecked", "deprecation"})
        void shouldMigrateOtherProceedingWithoutAdditionalProceeding() {
            CaseData caseData = CaseData.builder()
                .id(1L)
                .proceeding(FIRST_PROCEEDING)
                .build();

            Map<String,Object> caseDetailMap = new HashMap<>();
            caseDetailMap.put("proceeding", FIRST_PROCEEDING);

            CaseDetails caseDetails = CaseDetails.builder().data(caseDetailMap).build();
            underTest.migrateOtherProceedings(caseDetails, caseData, MIGRATION_ID);

            assertThat(caseDetailMap).containsKey("proceeding").containsKey("proceedings");
            List<Element<Proceeding>> migratedProceeding =
                (List<Element<Proceeding>>) caseDetailMap.get("proceedings");

            assertThat(migratedProceeding).hasSize(1);
            assertThat(migratedProceeding.get(0).getValue()).isEqualTo(FIRST_PROCEEDING);
        }

        @Test
        void shouldDoNothingIfNoProceeding() {
            CaseData caseData = CaseData.builder().id(1L).build();
            Map<String,Object> caseDetailMap = Map.of("id", 1L);
            CaseDetails caseDetails = CaseDetails.builder().data(caseDetailMap).build();

            assertThatThrownBy(() -> underTest.migrateOtherProceedings(caseDetails, caseData, MIGRATION_ID))
                .isInstanceOf(AssertionError.class)
                .hasMessage(format("Migration {id = %s}, case {%d} no proceeding found", MIGRATION_ID, 1L));
        }

        @Test
        @SuppressWarnings({"unchecked", "deprecation"})
        void shouldRollbackOtherProceeding() {
            List<Element<Proceeding>> migratedProceedings = new ArrayList<>();
            migratedProceedings.add(element(FIRST_PROCEEDING));
            migratedProceedings.addAll(OTHER_PROCEEDINGS);

            CaseData caseData = CaseData.builder()
                .id(1L)
                .proceedings(migratedProceedings)
                .build();

            Map<String,Object> caseDetailMap = new HashMap<>();
            caseDetailMap.put("proceeding", FIRST_PROCEEDING.toBuilder()
                .additionalProceedings(OTHER_PROCEEDINGS).build());
            caseDetailMap.put("proceedings", migratedProceedings);

            CaseDetails caseDetails = CaseDetails.builder().data(caseDetailMap).build();
            underTest.rollbackOtherProceedings(caseDetails, caseData, MIGRATION_ID);

            assertThat(caseDetailMap).doesNotContainKey("proceedings").containsKey("proceeding");

            Proceeding rollbackProceeding = (Proceeding) caseDetailMap.get("proceeding");

            assertThat(rollbackProceeding)
                .isEqualTo(FIRST_PROCEEDING.toBuilder().additionalProceedings(OTHER_PROCEEDINGS).build());
        }



        @Test
        @SuppressWarnings({"unchecked", "deprecation"})
        void shouldRollbackOtherProceedingIfOnlyOneProceedingExist() {
            List<Element<Proceeding>> migratedProceedings = new ArrayList<>();
            migratedProceedings.add(element(FIRST_PROCEEDING));

            CaseData caseData = CaseData.builder()
                .id(1L)
                .proceedings(migratedProceedings)
                .build();

            Map<String,Object> caseDetailMap = new HashMap<>();
            caseDetailMap.put("proceeding", FIRST_PROCEEDING);
            caseDetailMap.put("proceedings", migratedProceedings);

            CaseDetails caseDetails = CaseDetails.builder().data(caseDetailMap).build();
            underTest.rollbackOtherProceedings(caseDetails, caseData, MIGRATION_ID);

            assertThat(caseDetailMap).doesNotContainKey("proceedings").containsKey("proceeding");

            Proceeding rollbackProceeding = (Proceeding) caseDetailMap.get("proceeding");

            assertThat(rollbackProceeding).isEqualTo(FIRST_PROCEEDING);
        }
    }

    @Nested
    class RedactHearingTypeReason {

        @Test
        void shouldRedactHearingTypeReason() {
            Hearing hearing = Hearing.builder()
                .typeGiveReason("Testing REDACT THIS string")
                .type("test")
                .reason("reason")
                .timeFrame("timeFrame")
                .withoutNotice(YES.getValue())
                .withoutNoticeReason("withoutNoticeReason")
                .build();

            Hearing expected = hearing.toBuilder()
                .typeGiveReason("Testing *** string")
                .build();

            CaseData caseData = CaseData.builder()
                .hearing(hearing)
                .build();

            Map<String, Object> returned = underTest.redactTypeReason(caseData, MIGRATION_ID, 8, 19);

            assertThat(returned).extracting("hearing").isEqualTo(expected);
        }

        @Test
        void shouldThrowExceptionIfNoHearingToRedact() {
            CaseData caseData = CaseData.builder()
                .build();

            assertThrows(AssertionError.class, () -> underTest.redactTypeReason(caseData, MIGRATION_ID, 8, 19));
        }

        @Test
        void shouldThrowExceptionIfNoHearingReasonToRedact() {
            CaseData caseData = CaseData.builder()
                .hearing(Hearing.builder()
                    .type("test")
                    .build())
                .build();

            assertThrows(AssertionError.class, () -> underTest.redactTypeReason(caseData, MIGRATION_ID, 8, 19));
        }

    }

    @Nested
    class MigrateOthersToOthersV2 {
        private static final Element<Other> FIRST_OTHER = element(Other.builder().firstName("first").build());

        private static final Element<Other> ADDTIONAL_OTHER_1 = element(Other.builder().firstName("1").build());
        private static final Element<Other> ADDTIONAL_OTHER_2 = element(Other.builder().firstName("2").build());
        private static final Element<Other> ADDTIONAL_OTHER_3 = element(Other.builder().firstName("3").build());

        @SuppressWarnings("unchecked")
        @Test
        void shouldMigrateOthersToOthersV2() {
            Others others = Others.builder()
                .firstOther(FIRST_OTHER.getValue())
                .additionalOthers(List.of(ADDTIONAL_OTHER_1, ADDTIONAL_OTHER_2, ADDTIONAL_OTHER_3))
                .build();

            Map<String, Object> caseDetailsMap = new HashMap<>();
            caseDetailsMap.put("others", others);

            CaseData caseData = CaseData.builder()
                .id(1L)
                .others(others)
                .build();

            Map<String, Object> migratedCaseDetails =
                underTest.migrateOthersToOthersV2(caseData, caseDetailsMap, MIGRATION_ID);

            assertThat(migratedCaseDetails.get("others")).isEqualTo(others);

            List<Element<Other>> othersV2 = (List<Element<Other>>) migratedCaseDetails.get("othersV2");
            assertThat(othersV2).hasSize(4);
            assertThat(othersV2.get(0).getValue()).isEqualTo(FIRST_OTHER.getValue());
            assertThat(othersV2.get(1)).isEqualTo(ADDTIONAL_OTHER_1);
            assertThat(othersV2.get(2)).isEqualTo(ADDTIONAL_OTHER_2);
            assertThat(othersV2.get(3)).isEqualTo(ADDTIONAL_OTHER_3);
        }

        @SuppressWarnings("unchecked")
        @Test
        void shouldMigrateOthersToOthersV2IfFirstOtherNotExist() {
            Others others = Others.builder()
                .additionalOthers(List.of(ADDTIONAL_OTHER_1, ADDTIONAL_OTHER_2, ADDTIONAL_OTHER_3))
                .build();

            Map<String, Object> caseDetailsMap = new HashMap<>();
            caseDetailsMap.put("others", others);

            CaseData caseData = CaseData.builder()
                .id(1L)
                .others(others)
                .build();

            Map<String, Object> migratedCaseDetails =
                underTest.migrateOthersToOthersV2(caseData, caseDetailsMap, MIGRATION_ID);

            assertThat(migratedCaseDetails.get("others")).isEqualTo(others);

            List<Element<Other>> othersV2 = (List<Element<Other>>) migratedCaseDetails.get("othersV2");
            assertThat(othersV2).isEqualTo(List.of(ADDTIONAL_OTHER_1, ADDTIONAL_OTHER_2, ADDTIONAL_OTHER_3));
        }

        @SuppressWarnings("unchecked")
        @Test
        void shouldGetFirstOtherIdIfConfidentialFirstOtherExist() {
            Others others = Others.builder()
                .firstOther(FIRST_OTHER.getValue())
                .additionalOthers(List.of(ADDTIONAL_OTHER_1, ADDTIONAL_OTHER_2, ADDTIONAL_OTHER_3))
                .build();

            List<Element<Other>> confidentialOthers = List.of(FIRST_OTHER, ADDTIONAL_OTHER_2);

            Map<String, Object> caseDetailsMap = new HashMap<>();
            caseDetailsMap.put("others", others);
            caseDetailsMap.put("confidentialOthers", confidentialOthers);

            CaseData caseData = CaseData.builder()
                .id(1L)
                .others(others)
                .confidentialOthers(confidentialOthers)
                .build();

            Map<String, Object> migratedCaseDetails =
                underTest.migrateOthersToOthersV2(caseData, caseDetailsMap, MIGRATION_ID);

            assertThat(migratedCaseDetails.get("others")).isEqualTo(others);
            assertThat(migratedCaseDetails).extracting("confidentialOthers")
                .isEqualTo(confidentialOthers);
            assertThat(migratedCaseDetails).extracting("othersV2")
                .isEqualTo(List.of(FIRST_OTHER, ADDTIONAL_OTHER_1, ADDTIONAL_OTHER_2, ADDTIONAL_OTHER_3));
        }

        @SuppressWarnings("unchecked")
        @Test
        void shouldRollbackOthersV2ToOthers() {
            List<Element<Other>> othersV2 =
                List.of(FIRST_OTHER, ADDTIONAL_OTHER_1, ADDTIONAL_OTHER_2, ADDTIONAL_OTHER_3);

            Map<String, Object> caseDetailsMap = new HashMap<>();
            caseDetailsMap.put("othersV2", othersV2);

            CaseData caseData = CaseData.builder()
                .id(1L)
                .othersV2(othersV2)
                .build();

            Map<String, Object> migratedCaseDetails =
                underTest.rollbackOthersV2ToOthers(caseData, caseDetailsMap, MIGRATION_ID);

            assertThat(migratedCaseDetails).doesNotContainKey("othersV2");

            Others actualOthers = (Others) migratedCaseDetails.get("others");
            assertThat(actualOthers.getFirstOther()).isEqualTo(FIRST_OTHER.getValue());
            assertThat(actualOthers.getAdditionalOthers()).hasSize(3);
            assertThat(actualOthers.getAdditionalOthers())
                .isEqualTo(List.of(ADDTIONAL_OTHER_1, ADDTIONAL_OTHER_2, ADDTIONAL_OTHER_3));
        }

        @SuppressWarnings("unchecked")
        @Test
        void shouldRollbackOthersV2ToOthersIfOnlyOneOtherExist() {
            List<Element<Other>> othersV2 = List.of(FIRST_OTHER);

            Map<String, Object> caseDetailsMap = new HashMap<>();
            caseDetailsMap.put("othersV2", othersV2);

            CaseData caseData = CaseData.builder()
                .id(1L)
                .othersV2(othersV2)
                .build();

            Map<String, Object> migratedCaseDetails =
                underTest.rollbackOthersV2ToOthers(caseData, caseDetailsMap, MIGRATION_ID);

            assertThat(migratedCaseDetails).doesNotContainKey("othersV2");

            Others actualOthers = (Others) migratedCaseDetails.get("others");
            assertThat(actualOthers.getFirstOther()).isEqualTo(FIRST_OTHER.getValue());
            assertThat(actualOthers.getAdditionalOthers()).isNullOrEmpty();
        }

        @Test
        void shouldRollbackOthersV2ToOthersIfNoOtherExist() {
            List<Element<Other>> othersV2 = List.of();

            Map<String, Object> caseDetailsMap = new HashMap<>();
            caseDetailsMap.put("othersV2", othersV2);

            CaseData caseData = CaseData.builder()
                .id(1L)
                .othersV2(othersV2)
                .build();

            Map<String, Object> migratedCaseDetails =
                underTest.rollbackOthersV2ToOthers(caseData, caseDetailsMap, MIGRATION_ID);

            assertThat(migratedCaseDetails).doesNotContainKey("othersV2");
            assertThat(migratedCaseDetails.get("others")).isEqualTo(Others.builder().build());
        }
    }

    @Nested
    class RemoveDraftOrderFromAdditionalApplicationBundle {

        private final UUID bundleId = UUID.randomUUID();
        private final UUID orderToRemoveId = UUID.randomUUID();
        private final UUID orderToRetainId = UUID.randomUUID();
        private final UUID nonExistentBundleId = UUID.randomUUID();

        Element<DraftOrder> draftOrderToRemove = element(orderToRemoveId,
            DraftOrder.builder()
                .title("Order to remove")
                .build()
        );

        Element<DraftOrder> draftOrderToRetain = element(orderToRetainId,
            DraftOrder.builder()
                .title("Order to retain")
                .build()
        );

        private final Element<AdditionalApplicationsBundle> bundleWithOrder = element(bundleId,
            AdditionalApplicationsBundle.builder()
                .c2DocumentBundle(C2DocumentBundle.builder()
                    .draftOrdersBundle(List.of(draftOrderToRemove, draftOrderToRetain))
                    .build())
                .build());

        private final Element<AdditionalApplicationsBundle> bundleWithoutOrder = element(bundleId,
            AdditionalApplicationsBundle.builder()
                .c2DocumentBundle(C2DocumentBundle.builder()
                    .build())
                .build());

        private final CaseData caseDataWithBundle = CaseData.builder()
            .id(1L)
            .additionalApplicationsBundle(List.of(bundleWithOrder))
            .build();

        private final CaseData caseDataWithoutDraftOrder = CaseData.builder()
            .id(1L)
            .additionalApplicationsBundle(List.of(bundleWithoutOrder))
            .build();

        @Test
        void shouldRemoveDraftOrderFromBundle() {
            Map<String, Object> result = underTest.removeDraftOrderFromAdditionalApplication(caseDataWithBundle,
                MIGRATION_ID, bundleId, orderToRemoveId);

            Element<AdditionalApplicationsBundle> expectedBundle = element(bundleId,
                AdditionalApplicationsBundle.builder()
                    .c2DocumentBundle(C2DocumentBundle.builder()
                        .draftOrdersBundle(List.of(draftOrderToRetain))
                        .build())
                    .build());

            assertThat(result).containsEntry("additionalApplicationsBundle", List.of(expectedBundle));
        }

        @Test
        void shouldThrowExceptionIfBundleNotFound() {
            assertThatThrownBy(() -> underTest.removeDraftOrderFromAdditionalApplication(caseDataWithoutDraftOrder,
                MIGRATION_ID, nonExistentBundleId, orderToRemoveId))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("additional application bundle not found");
        }
    }

    @Nested
    class RemoveSupportingEvidenceBundleFromAdditionalApplication {
        @Test
        void shouldRemoveSupportingEvidenceBundleFromAdditionalApplication() {
            UUID bundleId = UUID.randomUUID();
            UUID evidenceToRemoveId = UUID.randomUUID();
            UUID evidenceToRetainId = UUID.randomUUID();

            Element<SupportingEvidenceBundle> evidenceToRemove = element(evidenceToRemoveId,
                SupportingEvidenceBundle.builder().name("evidence to remove").build());

            Element<SupportingEvidenceBundle> evidenceToRetain = element(evidenceToRetainId,
                SupportingEvidenceBundle.builder().name("evidence to retain").build());

            Element<AdditionalApplicationsBundle> applicationBundle = element(bundleId,
                AdditionalApplicationsBundle.builder()
                    .c2DocumentBundle(C2DocumentBundle.builder()
                        .supportingEvidenceBundle(List.of(evidenceToRemove, evidenceToRetain))
                        .build())
                    .build());

            Element<AdditionalApplicationsBundle> otherBundle = element(UUID.randomUUID(),
                AdditionalApplicationsBundle.builder()
                    .c2DocumentBundle(C2DocumentBundle.builder()
                        .supportingEvidenceBundle(List.of(evidenceToRemove, evidenceToRetain))
                        .build())
                    .build());

            CaseData caseData = CaseData.builder()
                .id(1L)
                .additionalApplicationsBundle(List.of(applicationBundle, otherBundle))
                .build();

            Map<String, Object> result = underTest.removeSupportingEvidenceBundleFromAdditionalApplication(caseData,
                MIGRATION_ID, bundleId, evidenceToRemoveId);


            Element<AdditionalApplicationsBundle> expectedBundle = element(bundleId,
                AdditionalApplicationsBundle.builder()
                    .c2DocumentBundle(C2DocumentBundle.builder()
                        .supportingEvidenceBundle(List.of(evidenceToRetain))
                        .build())
                    .build());

            assertThat(result).containsEntry("additionalApplicationsBundle", List.of(expectedBundle, otherBundle));
        }

        @Test
        void shouldThrowExceptionIfBundleNotFound() {
            UUID nonExistentBundleId = UUID.randomUUID();
            UUID evidenceToRemoveId = UUID.randomUUID();

            Stream.of(
                CaseData.builder().id(1L).additionalApplicationsBundle(new ArrayList<>()).build(),
                CaseData.builder().id(1L).additionalApplicationsBundle(null).build()
            ).forEach(caseData ->
                assertThatThrownBy(() -> underTest.removeSupportingEvidenceBundleFromAdditionalApplication(caseData,
                    MIGRATION_ID, nonExistentBundleId, evidenceToRemoveId))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("additional application bundle not found")
            );
        }

        @Test
        void shouldThrowExceptionIfC2OrEvidenceNotFound() {
            UUID bundleId = UUID.randomUUID();
            UUID evidenceToRemoveId = UUID.randomUUID();

            Stream.of(
                CaseData.builder()
                    .id(1L)
                    .additionalApplicationsBundle(List.of(
                        element(bundleId, AdditionalApplicationsBundle.builder().build())))
                    .build(),
                CaseData.builder()
                    .id(1L)
                    .additionalApplicationsBundle(List.of(
                        element(bundleId, AdditionalApplicationsBundle.builder()
                            .c2DocumentBundle(C2DocumentBundle.builder().build()).build())))
                    .build()
            ).forEach(caseData ->
                assertThatThrownBy(() -> underTest.removeSupportingEvidenceBundleFromAdditionalApplication(caseData,
                    MIGRATION_ID, bundleId, evidenceToRemoveId))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("C2DocumentBundle or SupportingEvidenceBundle is null"));
        }
    }

    @Nested
    class HearingJudgeEmailAddress {
        @Test
        void shouldRemoveTrailingOrFollowingPeriodFromEmail() {
            String email = ".test.account.@governmentspeltwrung.net";
            String expectedEmail = "test.account@governmentspeltwrung.net";

            assertThat(underTest.fixInvalidEmailAddressFormat(email)).isEqualTo(expectedEmail);
        }

        @Test
        void shouldFixJudgeEmailOnSpecifiedHearingBooking() {
            final UUID hearingId = UUID.randomUUID();
            final UUID otherHearingId = UUID.randomUUID();
            final Long caseId = 12345L;
            final String migrationId = "DFPL-2992";
            final HearingBooking expectedHearingBooking = HearingBooking.builder()
                .judgeAndLegalAdvisor(JudgeAndLegalAdvisor.builder()
                    .judgeEmailAddress("test.account@governmentspeltwrung.net")
                    .build())
                .build();

            HearingBooking hearingBooking = HearingBooking.builder()
                .judgeAndLegalAdvisor(JudgeAndLegalAdvisor.builder()
                    .judgeEmailAddress(".test.account.@governmentspeltwrung.net")
                    .build())
                .build();

            List<Element<HearingBooking>> hearingBookings = List.of(element(hearingId, hearingBooking),
                element(otherHearingId, HearingBooking.builder().build()));

            List<Element<HearingBooking>> fixedHearingBookings = underTest.replaceHearingJudgeEmailAddress(migrationId,
                hearingBookings, hearingId, caseId);

            assertThat(fixedHearingBookings.contains(element(hearingId, expectedHearingBooking))).isTrue();
        }
    }

    @Nested
    class RemoveStatementOfService {
        @Test
        void shouldRemoveStatementOfService() {
            Element<Recipients> statementOfService =
                element(Recipients.builder().email("recipient@test.com").name("Recipient").build());
            Element<Recipients> statementOfServiceToBeRemoved =
                element(Recipients.builder().email("removed@test.com").name("Removed").build());

            CaseData caseData = CaseData.builder()
                .statementOfService(List.of(statementOfService, statementOfServiceToBeRemoved))
                .build();

            Map<String, Object> result = underTest.removeStatementOfService(MIGRATION_ID, caseData,
                statementOfServiceToBeRemoved.getId().toString());

            assertThat(result).containsExactlyEntriesOf(Map.of("statementOfService", List.of(statementOfService)));
        }

        @Test
        void shouldThrowExceptionIfNoStatementOfService() {
            CaseData caseData = CaseData.builder()
                .build();

            assertThrows(AssertionError.class, () ->
                underTest.removeStatementOfService(MIGRATION_ID, caseData, UUID.randomUUID().toString()));
        }

        @Test
        void shouldThrowExceptionIfNoStatementOfServiceRemoved() {
            CaseData caseData = CaseData.builder()
                .statementOfService(wrapElementsWithUUIDs(Recipients.builder().build()))
                .build();

            assertThrows(AssertionError.class, () ->
                underTest.removeStatementOfService(MIGRATION_ID, caseData, UUID.randomUUID().toString()));
        }
    }

    @Nested
    class RemoveFirstOther {
        @Test
        void shouldRemoveFirstOtherAndLeaveAdditionalOthersIntact() {
            Other firstOther = Other.builder().name("First Other").build();
            Other additionalOther1 = Other.builder().name("Additional Other 1").build();
            Other additionalOther2 = Other.builder().name("Additional Other 2").build();
            Others others = Others.builder()
                .firstOther(firstOther)
                .additionalOthers(List.of(element(additionalOther1), element(additionalOther2)))
                .build();
            CaseData caseData = CaseData.builder()
                .id(123L)
                .others(others)
                .build();

            Map<String, Object> result = underTest.removeFirstOther(MIGRATION_ID, caseData);
            Others updatedOthers = (Others) result.get("others");

            assertThat(updatedOthers.getFirstOther()).isNull();
            assertThat(updatedOthers.getAdditionalOthers())
                .extracting(e -> e.getValue().getName())
                .containsExactly("Additional Other 1", "Additional Other 2");
        }

        @Test
        void shouldThrowIfFirstOtherIsNull() {
            Others others = Others.builder()
                .firstOther(null)
                .additionalOthers(List.of())
                .build();
            CaseData caseData = CaseData.builder()
                .id(456L)
                .others(others)
                .build();

            assertThrows(AssertionError.class, () -> underTest.removeFirstOther(MIGRATION_ID, caseData));
        }

        @Test
        void shouldThrowIfOthersIsNull() {
            CaseData caseData = CaseData.builder()
                .id(789L)
                .others(null)
                .build();

            assertThrows(AssertionError.class, () -> underTest.removeFirstOther(MIGRATION_ID, caseData));
        }
    }

    @Nested
    class UpdateCaseManagementLocationDFPL3213 {

        private static final String FLEETWOOD_EPIMMS_ID = "401452";
        private static final String BLACKPOOL_EPIMMS_ID = "214320";
        private static final String BLACKPOOL_COURT_CODE = "131";
        private static final String BLACKPOOL_COURT_NAME = "Family Court sitting at Blackpool";
        private static final String BLACKBURN_LANCASTER_DFJ_COURT = "blackburnLancasterDFJCourt";

        @Test
        void shouldSuccessfullyMigrateFleetwoodToBlackpool() {
            CaseLocation location = CaseLocation.builder()
                .baseLocation("401452")
                .region("4")
                .build();

            Court court = Court.builder()
                .code("438")
                .name("Family Court sitting at Fleetwood")
                .epimmsId("401452")
                .build();


            Address mockAddress = Address.builder().postcode("FY7 6AA").build();
            Orders orders = Orders.builder()
                .court("438")
                .address(mockAddress)
                .build();

            CaseData caseData = CaseData.builder()
                .id(1778521486149688L)
                .caseManagementLocation(location)
                .court(court)
                .orders(orders)
                .build();

            Map<String, Object> result = underTest.updateCaseManagementLocation(
                "DFPL-3213",
                caseData,
                FLEETWOOD_EPIMMS_ID,
                BLACKPOOL_EPIMMS_ID,
                BLACKPOOL_COURT_CODE,
                BLACKPOOL_COURT_NAME,
                BLACKBURN_LANCASTER_DFJ_COURT
            );

            // Assert
            assertThat(result).containsKey("caseManagementLocation");
            CaseLocation updatedLocation = (CaseLocation) result.get("caseManagementLocation");
            assertThat(updatedLocation).isNotNull();
            assertThat(updatedLocation.getBaseLocation()).isEqualTo("214320");

            assertThat(result).containsKey("court");
            Court updatedCourt = (Court) result.get("court");
            assertThat(updatedCourt).isNotNull();
            assertThat(updatedCourt.getCode()).isEqualTo("131");
            assertThat(updatedCourt.getEpimmsId()).isEqualTo("214320");
            assertThat(updatedCourt.getName()).isEqualTo("Family Court sitting at Blackpool");

            assertThat(result).containsKey("orders");
            Orders updatedOrders = (Orders) result.get("orders");
            assertThat(updatedOrders).isNotNull();
            assertThat(updatedOrders.getCourt()).isEqualTo("131");
            assertThat(updatedOrders.getAddress().getPostcode()).isEqualTo("FY7 6AA");

            assertThat(result)
                .containsEntry("blackburnLancasterDFJCourt", "131")
                .containsEntry("caseSummaryCourtName", "Family Court sitting at Blackpool");
        }

        @Test
        void shouldThrowAssertionErrorWhenCaseManagementLocationIsNull() {
            CaseData caseData = CaseData.builder()
                .id(1778521486149688L)
                .caseManagementLocation(null)
                .build();

            assertThatThrownBy(() -> underTest.updateCaseManagementLocation(
                "DFPL-3213",
                caseData,
                FLEETWOOD_EPIMMS_ID,
                BLACKPOOL_EPIMMS_ID,
                BLACKPOOL_COURT_CODE,
                BLACKPOOL_COURT_NAME,
                BLACKBURN_LANCASTER_DFJ_COURT
            ))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("caseManagementLocation structure is missing");
        }

        @Test
        void shouldThrowAssertionErrorWhenLocationIsNotFleetwood() {
            CaseLocation location = CaseLocation.builder()
                .baseLocation("111111")
                .region("1")
                .build();

            CaseData caseData = CaseData.builder()
                .id(1778521486149688L)
                .caseManagementLocation(location)
                .build();

            assertThatThrownBy(() -> underTest.updateCaseManagementLocation(
                "DFPL-3213",
                caseData,
                FLEETWOOD_EPIMMS_ID,
                BLACKPOOL_EPIMMS_ID,
                BLACKPOOL_COURT_CODE,
                BLACKPOOL_COURT_NAME,
                BLACKBURN_LANCASTER_DFJ_COURT
            ))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("expected base location 401452 but found: 111111");
        }

        @Test
        void shouldUpdateOrdersCourtToPrestonWhenBaseLocationMatches() {
            CaseLocation caseManagementLocation = CaseLocation.builder()
                .baseLocation("102476")
                .region("4")
                .build();

            Orders orders = Orders.builder()
                .court("438")
                .build();

            CaseData caseData = CaseData.builder()
                .id(1778521486149688L)
                .caseManagementLocation(caseManagementLocation)
                .orders(orders)
                .build();

            // Use underTest instead of migrateCaseService
            Map<String, Object> updates = underTest.updateOrdersCourt(
                "DFPL-3213-v2",
                caseData,
                "102476",
                "303"
            );

            assertThat(updates).containsKey("orders");
            Orders updatedOrders = (Orders) updates.get("orders");
            assertThat(updatedOrders.getCourt()).isEqualTo("303");
            assertThat(updates).doesNotContainKey("caseManagementLocation");
        }

        @Test
        void shouldThrowAssertionErrorWhenBaseLocationDoesNotMatch() {
            CaseLocation caseManagementLocation = CaseLocation.builder()
                .baseLocation("999999")
                .region("4")
                .build();

            CaseData caseData = CaseData.builder()
                .id(1778521486149688L)
                .caseManagementLocation(caseManagementLocation)
                .build();

            // Use underTest instead of migrateCaseService
            assertThatThrownBy(() -> underTest.updateOrdersCourt(
                "DFPL-3213-v2",
                caseData,
                "102476",
                "303"
            ))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("expected base location 102476 but found: 999999");
        }
    }

    @Nested
    class RemoveSolicitorEmailFromPlacementNotices {

        private static final String TARGET_ID = "0592fa9e-547c-4db0-8c08-6905489fcf8e";

        @Test
        @SuppressWarnings("unchecked")
        void shouldReturnTrueAndRemoveMatchingRespondentFromAllThreePlacementFields() {
            Element<Respondent> matchingElement = Element.<Respondent>builder()
                .id(UUID.fromString(TARGET_ID))
                .value(Respondent.builder().build())
                .build();

            Element<Respondent> keepElement = Element.<Respondent>builder()
                .id(UUID.randomUUID())
                .value(Respondent.builder().build())
                .build();

            Placement placementValue = Placement.builder()
                .placementRespondentsToNotify(List.of(matchingElement, keepElement))
                .build();

            Element<Placement> placementElement = Element.<Placement>builder()
                .id(UUID.randomUUID())
                .value(placementValue)
                .build();

            List<Element<Placement>> mockPlacementList = List.of(placementElement);

            // Stub the mapper to return our mock placement list
            Mockito.when(mapper.convertValue(
                Mockito.any(),
                Mockito.any(TypeReference.class)
            )).thenReturn(mockPlacementList);

            Map<String, Object> placementDataMock = new HashMap<>();
            placementDataMock.put("id", UUID.randomUUID().toString());
            placementDataMock.put("value", new HashMap<>());

            Map<String, Object> caseDataMap = new HashMap<>();
            caseDataMap.put("placements", new ArrayList<>(List.of(placementDataMock)));
            caseDataMap.put("placementsNonConfidential", new ArrayList<>(List.of(placementDataMock)));
            caseDataMap.put("placementsNonConfidentialNotices", new ArrayList<>(List.of(placementDataMock)));

            CaseDetails testCaseDetails = CaseDetails.builder()
                .id(1767800818952560L)
                .data(caseDataMap)
                .build();

            boolean isModified = underTest.removeSolicitorEmailFromPlacementNotices(testCaseDetails, TARGET_ID);

            // Assert
            assertThat(isModified).isTrue();
        }

        @Test
        @SuppressWarnings("unchecked")
        void shouldReturnFalseWhenNoMatchingIdIsFound() {
            Element<Respondent> respElement = Element.<Respondent>builder()
                .id(UUID.randomUUID())
                .value(Respondent.builder().build())
                .build();

            Placement placementValue = Placement.builder()
                .placementRespondentsToNotify(List.of(respElement))
                .build();

            Element<Placement> placementWrap = Element.<Placement>builder()
                .id(UUID.randomUUID())
                .value(placementValue)
                .build();

            List<Element<Placement>> mockPlacementList = List.of(placementWrap);

            // Stub the mapper
            Mockito.when(mapper.convertValue(
                Mockito.any(),
                Mockito.any(TypeReference.class)
            )).thenReturn(mockPlacementList);

            Map<String, Object> caseDataMap = new HashMap<>();
            caseDataMap.put("placements", List.of(new HashMap<>()));
            caseDataMap.put("placementsNonConfidential", List.of(new HashMap<>()));
            caseDataMap.put("placementsNonConfidentialNotices", List.of(new HashMap<>()));

            CaseDetails testCaseDetails = CaseDetails.builder().data(caseDataMap).build();

            boolean isModified = underTest.removeSolicitorEmailFromPlacementNotices(testCaseDetails, TARGET_ID);

            // Assert
            assertThat(isModified).isFalse();
        }

        @Test
        @SuppressWarnings("unchecked")
        void shouldReturnFalseWhenRespondentElementOrElementIdIsNull() {

            Element<Respondent> nullElement = null;
            Element<Respondent> nullIdElement = Element.<Respondent>builder()
                .id(null)
                .value(Respondent.builder().build())
                .build();

            List<Element<Respondent>> testList = new ArrayList<>();
            testList.add(nullElement);
            testList.add(nullIdElement);

            Placement corruptPlacementValue = Placement.builder()
                .placementRespondentsToNotify(testList)
                .build();

            Element<Placement> placementElement = Element.<Placement>builder()
                .id(UUID.randomUUID())
                .value(corruptPlacementValue)
                .build();

            List<Element<Placement>> mockPlacementList = List.of(placementElement);

            // Stub the mapper
            Mockito.when(mapper.convertValue(
                Mockito.any(),
                Mockito.any(TypeReference.class)
            )).thenReturn(mockPlacementList);

            Map<String, Object> caseDataMap = new HashMap<>();
            caseDataMap.put("placements", new ArrayList<>(List.of(new HashMap<>())));
            caseDataMap.put("placementsNonConfidential", new ArrayList<>(List.of(new HashMap<>())));
            caseDataMap.put("placementsNonConfidentialNotices", new ArrayList<>(List.of(new HashMap<>())));

            CaseDetails testCaseDetails = CaseDetails.builder()
                .id(1767800818952560L)
                .data(caseDataMap)
                .build();

            boolean isModified = underTest.removeSolicitorEmailFromPlacementNotices(testCaseDetails, TARGET_ID);

            // Assert
            assertThat(isModified).isFalse();
        }

        @Test
        void shouldReturnFalseAndSkipProcessingWhenAllPlacementFieldsAreNull() {
            Map<String, Object> emptyCaseDataMap = new HashMap<>();

            CaseDetails testCaseDetails = CaseDetails.builder()
                .id(1767800818952560L)
                .data(emptyCaseDataMap)
                .build();

            boolean isModified = underTest.removeSolicitorEmailFromPlacementNotices(testCaseDetails, TARGET_ID);

            // Assert
            assertThat(isModified).isFalse();
        }

        @Test
        @SuppressWarnings("unchecked")
        void shouldForceTrueBranchExecutionForAllInnerPlacementBlocks() {
            java.util.function.Supplier<List<Element<Placement>>> matchSupplier = () -> {
                Element<Respondent> matchingElement = Element.<Respondent>builder()
                    .id(UUID.fromString(TARGET_ID))
                    .value(Respondent.builder().build())
                    .build();
                Placement matchingPlacement = Placement.builder()
                    .placementRespondentsToNotify(List.of(matchingElement)).build();
                return List.of(Element.<Placement>builder().id(UUID.randomUUID()).value(matchingPlacement).build());
            };

            Mockito.when(mapper.convertValue(Mockito.any(), Mockito.any(TypeReference.class)))
                .thenReturn(matchSupplier.get())  // get ("placements")
                .thenReturn(matchSupplier.get())  // get ("placementsNonConfidentialNotices")
                .thenReturn(matchSupplier.get()); // get ("placementsNonConfidential")

            Map<String, Object> caseDataMap = new HashMap<>();
            caseDataMap.put("placements", new ArrayList<>(List.of(new HashMap<>())));
            caseDataMap.put("placementsNonConfidential", new ArrayList<>(List.of(new HashMap<>())));
            caseDataMap.put("placementsNonConfidentialNotices", new ArrayList<>(List.of(new HashMap<>())));

            CaseDetails testCaseDetails = CaseDetails.builder()
                .id(1767800818952560L)
                .data(caseDataMap)
                .build();

            boolean isModified = underTest.removeSolicitorEmailFromPlacementNotices(testCaseDetails, TARGET_ID);

            // Assert
            assertThat(isModified).isTrue();
        }
    }

    @Test
    void shouldRemoveTargetElementFromDraftOrdersRemovedAndKeepOthers() {
        UUID orderIdToRemove = UUID.fromString("13f8bfee-4ed0-40b2-87ac-0300552584d1");
        UUID orderIdToKeep = UUID.randomUUID();

        Element<HearingOrder> orderToRemove = element(orderIdToRemove, HearingOrder.builder().build());
        Element<HearingOrder> orderToKeep = element(orderIdToKeep, HearingOrder.builder().build());

        CaseData caseData = CaseData.builder()
            .id(1777371329249951L)
            .draftOrdersRemoved(List.of(orderToKeep, orderToRemove))
            .build();

        Map<String, Object> fields = underTest.removeDraftOrdersRemovedElement(
            caseData, "DFPL-3345", orderIdToRemove
        );

        @SuppressWarnings("unchecked")
        List<Element<HearingOrder>> result = (List<Element<HearingOrder>>) fields.get("draftOrdersRemoved");

        assertThat(result)
            .hasSize(1)
            .containsExactly(orderToKeep);
    }

    @Test
    void shouldThrowAssertionErrorWhenDraftOrdersRemovedIsEmpty() {
        UUID orderIdToRemove = UUID.fromString("13f8bfee-4ed0-40b2-87ac-0300552584d1");

        CaseData caseData = CaseData.builder()
            .id(1777371329249951L)
            .draftOrdersRemoved(List.of())
            .build();

        assertThatThrownBy(() -> underTest.removeDraftOrdersRemovedElement(caseData, "DFPL-3345", orderIdToRemove))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("draftOrdersRemoved collection is empty");
    }

    @Test
    void shouldThrowAssertionErrorWhenTargetElementNotFoundInDraftOrdersRemoved() {
        UUID orderIdToRemove = UUID.fromString("13f8bfee-4ed0-40b2-87ac-0300552584d1");
        UUID otherOrderId = UUID.randomUUID();

        CaseData caseData = CaseData.builder()
            .id(1777371329249951L)
            .draftOrdersRemoved(List.of(element(otherOrderId, HearingOrder.builder().build())))
            .build();

        assertThatThrownBy(() -> underTest.removeDraftOrdersRemovedElement(caseData, "DFPL-3345", orderIdToRemove))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("target element " + orderIdToRemove + " not found in draftOrdersRemoved");
    }

    @Test
    void shouldUpdateChildStatusWithFinalOrderIssued() {
        UUID childOneId = UUID.randomUUID();
        UUID childTwoId = UUID.randomUUID();
        UUID childThreeId = UUID.randomUUID();
        Child childOne = Child.builder()
            .party(ChildParty.builder().firstName("One").lastName("Child").build())
            .finalOrderIssued(YES.getValue())
            .build();
        Child childTwo = Child.builder()
            .party(ChildParty.builder().firstName("Two").lastName("Child").build())
            .finalOrderIssued(YES.getValue())
            .finalOrderIssuedType(Order.C32A_CARE_ORDER.getTitle())
            .build();
        Child childThree = Child.builder()
            .party(ChildParty.builder().firstName("Three").lastName("Child").build())
            .finalOrderIssued(NO.getValue())
            .build();

        CaseData caseData = CaseData.builder()
            .id(1L)
            .children1(List.of(
                element(childOneId, childOne),
                element(childTwoId, childTwo),
                element(childThreeId, childThree)))
            .orderCollection(wrapElementsWithUUIDs(
                GeneratedOrder.builder()
                    .type(Order.C32A_CARE_ORDER.getHistoryTitle())
                    .orderType(Order.C32A_CARE_ORDER.toString())
                    .markedFinal(YES.getValue())
                    .children(List.of(element(childOneId, childOne), element(childTwoId, childTwo)))
                    .dateTimeIssued(LocalDateTime.now().minusDays(1))
                    .build(),
                GeneratedOrder.builder()
                    .type("Final")
                    .orderType(Order.C21_BLANK_ORDER.toString())
                    .markedFinal(YES.getValue())
                    .children(List.of(element(childOneId, childOne), element(childTwoId, childTwo)))
                    .build(),
                GeneratedOrder.builder()
                    .type("Final")
                    .orderType(Order.C23_EMERGENCY_PROTECTION_ORDER.toString())
                    .markedFinal(YES.getValue())
                    .children(List.of(element(childOneId, childOne), element(childTwoId, childTwo)))
                    .build(),
                GeneratedOrder.builder()
                    .type(Order.C26_SECURE_ACCOMMODATION_ORDER.getHistoryTitle())
                    .orderType(Order.C26_SECURE_ACCOMMODATION_ORDER.toString())
                    .markedFinal(YES.getValue())
                    .children(List.of(element(childOneId, childOne), element(childTwoId, childTwo)))
                    .dateTimeIssued(LocalDateTime.now().minusDays(100))
                    .build()))
            .confidentialOrders(ConfidentialGeneratedOrders.builder()
                .orderCollectionCTSC(wrapElementsWithUUIDs(
                    GeneratedOrder.builder()
                        .type(Order.C35A_SUPERVISION_ORDER.getHistoryTitle())
                        .orderType(Order.C35A_SUPERVISION_ORDER.toString())
                        .markedFinal(YES.getValue())
                        .children(List.of(element(childThreeId, childThree)))
                        .dateTimeIssued(LocalDateTime.now().minusDays(2))
                        .build(),
                    GeneratedOrder.builder()
                        .type(Order.A70_PLACEMENT_ORDER.getHistoryTitle())
                        .orderType(Order.A70_PLACEMENT_ORDER.toString())
                        .markedFinal(YES.getValue())
                        .children(List.of(element(childOneId, childOne)))
                        .dateTimeIssued(LocalDateTime.now())
                        .build()))
                .build())
            .build();

        Map<String, Object> actualUpdate = underTest.updateChildStatusWithFinalOrderIssued(MIGRATION_ID, caseData);

        assertThat(actualUpdate).containsOnlyKeys("children1");


        assertThat(actualUpdate.get("children1")).isEqualTo(List.of(
            element(childOneId, childOne.toBuilder()
                .finalOrderIssuedType(Order.A70_PLACEMENT_ORDER.getTitle())
                .build()),
            element(childTwoId, childTwo),
            element(childThreeId, childThree.toBuilder()
                .finalOrderIssued(YES.getValue())
                .finalOrderIssuedType(Order.C35A_SUPERVISION_ORDER.getTitle()).build())
        ));
    }

    @Test
    void shouldUseLatestIssueOrUploadTimeWhenMultipleFinalOrdersExistForAChild() {
        UUID childId = UUID.randomUUID();

        Child child = Child.builder()
            .party(ChildParty.builder().firstName("One").lastName("Child").build())
            .finalOrderIssued(NO.getValue())
            .build();

        CaseData caseData = CaseData.builder()
            .id(1L)
            .children1(List.of(element(childId, child)))
            .orderCollection(wrapElementsWithUUIDs(
                GeneratedOrder.builder()
                    .type(Order.C32A_CARE_ORDER.getHistoryTitle())
                    .orderType(Order.C32A_CARE_ORDER.toString())
                    .markedFinal(YES.getValue())
                    .children(List.of(element(childId, child)))
                    .dateTimeIssued(LocalDateTime.now().minusDays(2))
                    .build(),
                GeneratedOrder.builder()
                    .type(Order.C35A_SUPERVISION_ORDER.getHistoryTitle())
                    .orderType(Order.C35A_SUPERVISION_ORDER.toString())
                    .markedFinal(YES.getValue())
                    .children(List.of(element(childId, child)))
                    .dateTimeIssued(LocalDateTime.now().minusDays(1))
                    .build(),
                GeneratedOrder.builder()
                    .type("Final")
                    .orderType(Order.A70_PLACEMENT_ORDER.toString())
                    .markedFinal(YES.getValue())
                    .children(List.of(element(childId, child)))
                    .document(DocumentReference.builder().uploadedTimestamp(LocalDateTime.now()).build())
                    .build()))
            .build();

        Map<String, Object> actualUpdate = underTest.updateChildStatusWithFinalOrderIssued(MIGRATION_ID, caseData);

        assertThat(actualUpdate).containsOnlyKeys("children1");
        assertThat(actualUpdate.get("children1")).isEqualTo(List.of(
            element(childId, child.toBuilder()
                .finalOrderIssued(YES.getValue())
                .finalOrderIssuedType(Order.A70_PLACEMENT_ORDER.getTitle())
                .build())
        ));
    }

    @Test
    void shouldNotUpdateChildStatusWithoutFinalOrderIssued() {
        UUID childOneId = UUID.randomUUID();
        UUID childTwoId = UUID.randomUUID();
        Child childOne = Child.builder()
            .party(ChildParty.builder().firstName("One").lastName("Child").build())
            .finalOrderIssued(NO.getValue())
            .build();
        Child childTwo = Child.builder()
            .party(ChildParty.builder().firstName("Two").lastName("Child").build())
            .finalOrderIssued(YES.getValue())
            .finalOrderIssuedType(Order.C32A_CARE_ORDER.getTitle())
            .build();

        CaseData caseData = CaseData.builder()
            .id(1L)
            .children1(List.of(
                element(childOneId, childOne),
                element(childTwoId, childTwo)))
            .orderCollection(wrapElementsWithUUIDs(
                GeneratedOrder.builder()
                    .type("Final")
                    .orderType(Order.C32A_CARE_ORDER.toString())
                    .markedFinal(YES.getValue())
                    .children(List.of(element(childTwoId, childTwo)))
                    .dateTimeIssued(LocalDateTime.now().minusDays(1))
                    .build(),
                GeneratedOrder.builder()
                    .type("Final")
                    .orderType("some invalid type")
                    .markedFinal(YES.getValue())
                    .children(List.of(element(childTwoId, childTwo)))
                    .dateTimeIssued(LocalDateTime.now())
                    .build()))
            .build();

        assertThatThrownBy(() -> underTest.updateChildStatusWithFinalOrderIssued(MIGRATION_ID, caseData))
            .isInstanceOf(AssertionError.class)
            .hasMessage(format("Migration {id = %s, case reference = %s}, no child requires update", MIGRATION_ID, 1L));
    }

    @Test
    void shouldUpdateOnlyTheApplicantsOrganisationId() {
        UUID applicantId = UUID.randomUUID();
        LocalAuthority applicant = LocalAuthority.builder()
            .id("OLDORG1")
            .name("NH Solicitors LLP")
            .email("family@example.com")
            .build();
        Element<LocalAuthority> otherEntry = Element.<LocalAuthority>builder()
            .id(UUID.randomUUID())
            .value(LocalAuthority.builder().id("OTHER01").build())
            .build();
        CaseData caseData = caseWithApplicant(applicantId, applicant, otherEntry);

        var result = underTest.updateApplicantOrganisationId(caseData, applicantId, "OLDORG1", "NEWORG1");

        assertThat(result.get("localAuthorities")).containsExactly(
            Element.<LocalAuthority>builder()
                .id(applicantId)
                .value(applicant.toBuilder().id("NEWORG1").build())
                .build(),
            otherEntry
        );
        assertThat(caseData.getLocalAuthorities().get(0).getValue().getId()).isEqualTo("OLDORG1");
    }

    @Test
    void shouldLeaveApplicantUnchangedWhenOrganisationIdAlreadyMatches() {
        UUID applicantId = UUID.randomUUID();
        CaseData caseData = caseWithApplicant(applicantId, "NEWORG1");

        var result = underTest.updateApplicantOrganisationId(caseData, applicantId, "OLDORG1", "NEWORG1");

        assertThat(result.get("localAuthorities")).isEqualTo(caseData.getLocalAuthorities());
    }

    @Test
    void shouldRejectAnUnexpectedApplicantOrganisationId() {
        UUID applicantId = UUID.randomUUID();
        CaseData caseData = caseWithApplicant(applicantId, "OTHER01");

        assertThatThrownBy(() ->
            underTest.updateApplicantOrganisationId(caseData, applicantId, "OLDORG1", "NEWORG1"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Unexpected organisation ID for applicant");
    }

    @Test
    void shouldRejectAMissingApplicantEntry() {
        CaseData caseData = caseWithApplicant(UUID.randomUUID(), "OLDORG1");
        UUID missingApplicantId = UUID.randomUUID();

        assertThatThrownBy(() ->
            underTest.updateApplicantOrganisationId(caseData, missingApplicantId, "OLDORG1", "NEWORG1"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Applicant entry not found");
    }

    private CaseData caseWithApplicant(UUID applicantId, String orgId) {
        return CaseData.builder()
            .localAuthorities(List.of(Element.<LocalAuthority>builder()
                .id(applicantId)
                .value(LocalAuthority.builder().id(orgId).build())
                .build()))
            .build();
    }

    private CaseData caseWithApplicant(UUID applicantId, LocalAuthority applicant, Element<LocalAuthority> otherEntry) {
        return CaseData.builder()
            .localAuthorities(List.of(
                Element.<LocalAuthority>builder().id(applicantId).value(applicant).build(),
                otherEntry
            ))
            .build();
    }
}
