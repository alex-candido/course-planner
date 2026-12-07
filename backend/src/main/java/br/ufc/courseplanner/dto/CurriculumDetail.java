package br.ufc.courseplanner.dto;

import java.util.Comparator;
import java.util.List;

import br.ufc.courseplanner.model.Activity;
import br.ufc.courseplanner.model.CurricularComponent;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.CurriculumComponent;
import io.swagger.v3.oas.annotations.media.Schema;

public record CurriculumDetail(String slug, String code, CourseInfo course, Curriculum.HourLimits limits,
		int standardSemesters, int minSemesters, int maxSemesters, List<CurriculumRef> curricula,
		List<CurriculumItem> components, List<TrackView> tracks) {
	public record CourseInfo(String slug, String name, String degree, String shift, String institutionSlug,
			String institutionAcronym, String institutionName, String campusSlug, String campusName,
			String campusCity, String campusState) {
	}

	public record CurriculumItem(String code, String name, int hours, String kind, boolean mandatory, boolean activity,
			boolean scheduledInTerms, @Schema(nullable = true) Integer suggestedTerm, List<String> prerequisites) {
	}

	public record TrackView(String slug, String name, @Schema(nullable = true) String description, List<String> components) {
	}

	public static CurriculumDetail of(Curriculum curriculum) {
		var course = curriculum.getCourse();
		var campus = course.getCampus();
		var institution = course.getInstitution();
		return new CurriculumDetail(curriculum.getPublicSlug(), curriculum.getCode(),
				new CourseInfo(course.getPublicSlug(), course.getName(), course.getDegree().getLabel(),
						course.getShift().getLabel(), institution.getSlug(), institution.getAcronym(),
						institution.getName(), campus.getSlug(), campus.getName(), campus.getCity(), campus.getState()),
				curriculum.getLimits(), curriculum.getStandardSemesters(), curriculum.getMinSemesters(),
				curriculum.getMaxSemesters(),
				course.getCurricula().stream().sorted(Comparator.comparing(Curriculum::getCode).reversed())
						.map(CurriculumRef::of).toList(),
				curriculum.getComponents().stream().map(CurriculumDetail::item).toList(),
				curriculum.getTracks().stream().map(t -> new TrackView(t.getSlug(), t.getName(), t.getDescription(),
						t.getComponents().stream().map(CurricularComponent::getCode).sorted().toList())).toList());
	}

	private static CurriculumItem item(CurriculumComponent item) {
		var c = item.getComponent();
		return new CurriculumItem(c.getCode(), c.getName(), c.getWorkloadHours(), c.kindLabel(), item.isMandatory(),
				c instanceof Activity, c.isScheduledInTerms(), item.getSuggestedTerm(),
				item.getPrerequisites().stream().map(CurricularComponent::getCode).sorted().toList());
	}
}
