package com.aotr;

import com.aotr.dto.request.SectionRequest;
import com.aotr.dto.request.SubjectRequest;
import com.aotr.entity.Path;
import com.aotr.entity.PathCode;
import com.aotr.entity.Section;
import com.aotr.entity.Subject;
import com.aotr.entity.SubjectPathPlacement;
import com.aotr.entity.UserAccount;
import com.aotr.exception.BusinessRuleException;
import com.aotr.repository.PathRepository;
import com.aotr.repository.SectionRepository;
import com.aotr.repository.SubjectRepository;
import com.aotr.repository.UserAccountRepository;
import com.aotr.service.impl.CurriculumServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class CurriculumServiceTest {
    private final PathRepository paths = mock(PathRepository.class);
    private final SubjectRepository subjects = mock(SubjectRepository.class);
    private final SectionRepository sections = mock(SectionRepository.class);
    private final UserAccountRepository users = mock(UserAccountRepository.class);
    private CurriculumServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CurriculumServiceImpl(paths, subjects, sections, users);
    }

    @Test
    void createsSubjectUsingFixedPathAndOwnerScope() {
        UUID ownerId = UUID.randomUUID();
        UserAccount owner = new UserAccount("learner@example.test", "hash");
        Path path = new Path(PathCode.AI, "AI");
        when(users.findById(ownerId)).thenReturn(Optional.of(owner));
        when(paths.findByCode(PathCode.AI)).thenReturn(Optional.of(path));
        when(subjects.save(any(Subject.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(service.createSubject(ownerId, "ai",
                new SubjectRequest(" Secure APIs ", "security", "advanced", 20, SubjectPathPlacement.OUTSIDE)))
                .extracting("name", "fusion", "difficulty", "studyHours", "pathPlacement")
                .containsExactly("Secure APIs", "security", "advanced", 20, SubjectPathPlacement.OUTSIDE);
        verify(subjects).save(any(Subject.class));
    }

    @Test
    void defaultsLegacySubjectPlacementInsideAndAllowsOwnedUpdates() {
        UUID ownerId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        Subject subject = new Subject(new UserAccount("learner@example.test", "hash"),
                new Path(PathCode.AI, "AI"), "APIs");
        when(subjects.findByIdAndOwnerId(subjectId, ownerId)).thenReturn(Optional.of(subject));
        assertThat(subject.getPathPlacement()).isEqualTo(SubjectPathPlacement.INSIDE);
        assertThat(service.updateSubject(ownerId, subjectId,
                new SubjectRequest("APIs", null, null, null, SubjectPathPlacement.OUTSIDE)).pathPlacement())
                .isEqualTo(SubjectPathPlacement.OUTSIDE);
    }

    @Test
    void clearedSectionIdentityCannotBeChanged() {
        UUID ownerId = UUID.randomUUID();
        Section section = new Section(
                new Subject(new UserAccount("learner@example.test", "hash"),
                        new Path(PathCode.AI, "AI"), "APIs"),
                1, "api-auth", "API Authentication");
        section.markCleared();
        when(sections.findByIdAndSubjectOwnerId(any(), eq(ownerId))).thenReturn(Optional.of(section));

        assertThatThrownBy(() -> service.updateSection(ownerId, UUID.randomUUID(),
                new SectionRequest(2, "renamed", "Renamed")))
                .isInstanceOf(BusinessRuleException.class);
        assertThat(section.getSectionOrder()).isEqualTo(1);
        assertThat(section.getSkillKey()).isEqualTo("api-auth");
        verify(sections, never()).save(any());
    }

    @Test
    void unclearedSectionCanBeEditedWithoutASectionCountLimit() {
        UUID ownerId = UUID.randomUUID();
        Section section = new Section(
                new Subject(new UserAccount("learner@example.test", "hash"),
                        new Path(PathCode.AI, "AI"), "APIs"),
                99, "old", "Old");
        when(sections.findByIdAndSubjectOwnerId(any(), eq(ownerId))).thenReturn(Optional.of(section));

        service.updateSection(ownerId, UUID.randomUUID(),
                new SectionRequest(99, "new", "New"));

        assertThat(section.getSkillKey()).isEqualTo("new");
        assertThat(section.getSkillName()).isEqualTo("New");
    }
}
