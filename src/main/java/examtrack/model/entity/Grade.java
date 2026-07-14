package examtrack.model.entity;

import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Entity
@Table
public class Grade {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;


	@Column
	@Nullable
	private Character grade = null;

	@Column
	@Nullable
	private Boolean passed = null;

	@Column
	@Nullable
	private Long points = null;

	@Column(columnDefinition = "TEXT")
	@Nullable
	@Setter
	private String description = null;

	@Column
	@NotNull
	@Setter
	private LocalDateTime date = null;

	@ManyToOne
	@JoinColumn(name = "course_id", foreignKey = @ForeignKey(name = "fk_grade_course"))
	private Course course = null;


	@OneToOne
	@JoinColumn(name = "exam_id", unique = true, foreignKey = @ForeignKey(name = "fk_grade_exam"))
	private Exam exam = null;


	public static Grade createCourseGrade(Course course, Long points) {
		Grade courseGrade = new Grade();
		courseGrade.setCourse(course);
		courseGrade.setPoints(points);
		return courseGrade;
	}

	public static Grade createCourseGrade(Course course, Boolean passed) {
		Grade courseGrade = new Grade();
		courseGrade.setCourse(course);
		courseGrade.setPassed(passed);
		return courseGrade;
	}

	public static Grade createCourseGrade(Course course, Character grade) {
		Grade courseGrade = new Grade();
		courseGrade.setCourse(course);
		courseGrade.setGrade(grade);
		return courseGrade;
	}


	public static Grade createExamGrade(Exam exam, Long points) {
		Grade examGrade = new Grade();
		examGrade.setExam(exam);
		examGrade.setPoints(points);
		return examGrade;
	}

	public static Grade createExamGrade(Exam exam, Boolean passed) {
		Grade examGrade = new Grade();
		examGrade.setExam(exam);
		examGrade.setPassed(passed);
		return examGrade;
	}

	public static Grade createExamGrade(Exam exam, Character grade) {
		Grade examGrade = new Grade();
		examGrade.setExam(exam);
		examGrade.setGrade(grade);
		return examGrade;
	}


	public boolean isGrade() {
		return grade != null;
	}

	public boolean isPassed() {
		return passed != null;
	}

	public boolean isExamGrade() {
		return exam != null;
	}

	public boolean isCourseGrade() {
		return course != null;
	}

	/**
	 * Gets the value of grade entity
	 *
	 * @return an object which contains the grade value which may be either a Character, a Boolean or a Long value
	 */
	public Object getGradeValue() {
		if (grade != null) {
			return grade;
		}
		if (passed != null) {
			return passed;
		}
		return points;
	}

	/**
	 * Gets the value of grade entity as string
	 * Replaces true/false to pass/fail
	 *
	 * @return string value of the grade
	 */
	public String getGradeStringValue() {
		if (grade != null) {
			return grade.toString();
		}
		if (passed != null) {
			return passed? "Pass" : "Fail";
		}
		if (points != null) {
			return points.toString();
		}
		return "N/A";
	}

	/**
	 * Sets grade value while setting passed and points values to null
	 */
	public void setGrade(Character grade) {
		if (passed != null) {
			passed = null;
		} else if (points != null) {
			points = null;
		}
		this.grade = grade;
	}

	/**
	 * Sets passed value while setting grade and points values to null
	 */
	public void setPassed(Boolean passed) {
		if (grade != null) {
			grade = null;
		} else if (points != null) {
			points = null;
		}
		this.passed = passed;
	}

	/**
	 * Sets points value while setting grade and passed values to null
	 */
	public void setPoints(Long points) {
		if (grade != null) {
			grade = null;
		} else if (passed != null) {
			passed = null;
		}
		this.points = points;
	}

	/**
	 * Sets exam field while clearing value of course field
	 */
	public void setExam(Exam exam) {
		if (course != null) {
			course = null;
		}
		this.exam = exam;
	}

	/**
	 * Sets course field while clearing value of exam field
	 */
	public void setCourse(Course course) {
		if (exam != null) {
			exam = null;
		}
		this.course = course;
	}
}
