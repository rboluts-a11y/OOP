package org.example;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class StudentRecordPossibilitiesTest {

    private static final double EPS = 0.001;

    private static final int[] DIFFERENTIATED_CREDITS_PER_SEMESTER = {
            3, 3, 6, 5, 4, 6, 4, 4
    };

    private static final int[] EXAMS_PER_SEMESTER = {
            3, 3, 2, 5, 3, 2, 1, 0
    };

    private static final int[] CREDITS_PER_SEMESTER = {
            3, 2, 0, 0, 0, 0, 1, 1
    };

    private static void addFullStudyPlan(
            StudentRecord record,
            Grade[] differentiatedGrades,
            Grade[] examGrades,
            Grade[] creditGrades,
            Grade qualificationWorkGrade
    ) {
        if (differentiatedGrades.length != 35
                || examGrades.length != 19
                || creditGrades.length != 7) {
            throw new IllegalArgumentException("Неправильное количество оценок");
        }
        int diffIndex = 0;
        int examIndex = 0;
        int creditIndex = 0;
        for (int semester = 1; semester <= 8; semester++) {
            for (int i = 1; i <= DIFFERENTIATED_CREDITS_PER_SEMESTER[semester - 1]; i++) {
                add(record, semester, "S" + semester + " Дифф. зачёт " + i,
                        Subject.AssessmentType.DIFFERENTIATED_CREDIT,
                        differentiatedGrades[diffIndex++]);
            }
            for (int i = 1; i <= EXAMS_PER_SEMESTER[semester - 1]; i++) {
                add(record, semester, "S" + semester + " Экзамен " + i,
                        Subject.AssessmentType.EXAM,
                        examGrades[examIndex++]);
            }
            for (int i = 1; i <= CREDITS_PER_SEMESTER[semester - 1]; i++) {
                add(record, semester, "S" + semester + " Зачёт " + i,
                        Subject.AssessmentType.CREDIT,
                        creditGrades[creditIndex++]);
            }
        }
        if (qualificationWorkGrade != null) {
            record.addQualificationWorkGrade(qualificationWorkGrade);
        }
    }

    private static StudentRecord createRecord(
            StudentRecord.StudyForm studyForm,
            int numberOfSemesters,
            int currentSemesterNumber
    ) {
        StudentRecord record = new StudentRecord(studyForm);
        for (int i = 0; i < numberOfSemesters; i++) {
            record.addSemester();
        }
        record.setCurrentSemesterNumber(currentSemesterNumber);
        return record;
    }

    private static void add(
            StudentRecord record,
            int semester,
            String name,
            Subject.AssessmentType type,
            Grade... grades
    ) {
        record.addSubject(semester, new Subject(name, type));
        for (Grade grade : grades) {
            record.addGrade(semester, name, grade);
        }
    }

    private static void addMany(
            StudentRecord record,
            int semester,
            String prefix,
            Subject.AssessmentType type,
            Grade grade,
            int count
    ) {
        for (int i = 1; i <= count; i++) {
            add(record, semester, prefix + i, type, grade);
        }
    }

    private static Grade[] grades(int count, Grade defaultGrade, int excellentCount) {
        Grade[] result = new Grade[count];
        Arrays.fill(result, defaultGrade);
        for (int i = 0; i < excellentCount; i++) {
            result[i] = Grade.EXCELLENT;
        }
        return result;
    }

    private static Grade[] grades(int count, Grade grade) {
        Grade[] result = new Grade[count];
        Arrays.fill(result, grade);
        return result;
    }

    private static Arguments scenario(
            String name,
            StudentRecord.StudyForm studyForm,
            int semesters,
            int currentSemester,
            double average,
            boolean transfer,
            boolean redDiploma,
            boolean scholarship,
            Consumer<StudentRecord> setup
    ) {
        StudentRecord record = createRecord(studyForm, semesters, currentSemester);
        setup.accept(record);
        return Arguments.of(
                name, record, average, transfer, redDiploma, scholarship
        );
    }

    private static List<Arguments> possibilityScenarios() {
        return List.of(
                scenario("Empty record",
                        StudentRecord.StudyForm.PAID, 1, 1,
                        0.0, false, true, true,
                        record -> {}),
                scenario("Average uses last grades and ignores ordinary credits",
                        StudentRecord.StudyForm.PAID, 2, 2,
                        4.33, true, true, false,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.SATISFACTORY, Grade.EXCELLENT);
                            add(record, 1, "Физика",
                                    Subject.AssessmentType.DIFFERENTIATED_CREDIT,
                                    Grade.GOOD);
                            add(record, 1, "Физкультура",
                                    Subject.AssessmentType.CREDIT,
                                    Grade.PASS);
                            add(record, 2, "Программирование",
                                    Subject.AssessmentType.EXAM,
                                    Grade.GOOD);
                            add(record, 2, "История",
                                    Subject.AssessmentType.CREDIT,
                                    Grade.PASS);
                        }),
                scenario("Ordinary credits do not affect average or scholarship",
                        StudentRecord.StudyForm.BUDGET, 1, 1,
                        4.5, false, true, true,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.EXCELLENT);
                            add(record, 1, "Физика",
                                    Subject.AssessmentType.DIFFERENTIATED_CREDIT,
                                    Grade.GOOD);
                            add(record, 1, "Физкультура",
                                    Subject.AssessmentType.CREDIT,
                                    Grade.PASS);
                        }),
                scenario("Budget student cannot transfer to budget again",
                        StudentRecord.StudyForm.BUDGET, 2, 2,
                        5.0, false, true, true,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.EXCELLENT);
                            add(record, 2, "Программирование",
                                    Subject.AssessmentType.EXAM,
                                    Grade.EXCELLENT);
                        }),
                scenario("Paid student cannot transfer before second semester",
                        StudentRecord.StudyForm.PAID, 1, 1,
                        5.0, false, true, true,
                        record -> add(record, 1, "Математический анализ",
                                Subject.AssessmentType.EXAM,
                                Grade.EXCELLENT)),
                scenario("Differentiated credit with grade three does not prevent transfer",
                        StudentRecord.StudyForm.PAID, 2, 2,
                        3.67, true, false, false,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.GOOD);
                            add(record, 2, "Физика",
                                    Subject.AssessmentType.DIFFERENTIATED_CREDIT,
                                    Grade.SATISFACTORY);
                            add(record, 2, "Программирование",
                                    Subject.AssessmentType.EXAM,
                                    Grade.GOOD);
                        }),
                scenario("Exam with grade three prevents transfer",
                        StudentRecord.StudyForm.PAID, 2, 2,
                        4.0, false, false, false,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.SATISFACTORY);
                            add(record, 2, "Программирование",
                                    Subject.AssessmentType.EXAM,
                                    Grade.EXCELLENT);
                        }),
                scenario("Transfer checks only two last semesters",
                        StudentRecord.StudyForm.PAID, 3, 3,
                        4.0, true, false, true,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.SATISFACTORY);
                            add(record, 2, "Физика",
                                    Subject.AssessmentType.EXAM,
                                    Grade.GOOD);
                            add(record, 3, "Программирование",
                                    Subject.AssessmentType.EXAM,
                                    Grade.EXCELLENT);
                        }),
                scenario("Unresolved fail in ordinary credit",
                        StudentRecord.StudyForm.PAID, 2, 2,
                        5.0, false, false, false,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.EXCELLENT);
                            add(record, 2, "Физкультура",
                                    Subject.AssessmentType.CREDIT,
                                    Grade.FAIL);
                        }),
                scenario("Retake uses last grade but prevents increased scholarship",
                        StudentRecord.StudyForm.PAID, 2, 2,
                        4.5, true, true, false,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.SATISFACTORY, Grade.EXCELLENT);
                            add(record, 2, "Физика",
                                    Subject.AssessmentType.DIFFERENTIATED_CREDIT,
                                    Grade.GOOD);
                        }),
                scenario("Scholarship in first semester checks only first semester",
                        StudentRecord.StudyForm.BUDGET, 2, 1,
                        4.0, false, false, true,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.EXCELLENT);
                            add(record, 2, "Физика",
                                    Subject.AssessmentType.EXAM,
                                    Grade.SATISFACTORY);
                        }),
                scenario("Scholarship in later semester checks only two last semesters",
                        StudentRecord.StudyForm.PAID, 3, 3,
                        4.0, true, false, true,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.SATISFACTORY);
                            add(record, 2, "Физика",
                                    Subject.AssessmentType.DIFFERENTIATED_CREDIT,
                                    Grade.GOOD);
                            add(record, 3, "Программирование",
                                    Subject.AssessmentType.EXAM,
                                    Grade.EXCELLENT);
                        }),
                scenario("Scholarship is unavailable after retake",
                        StudentRecord.StudyForm.PAID, 2, 2,
                        4.5, true, true, false,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.GOOD, Grade.EXCELLENT);
                            add(record, 2, "Физика",
                                    Subject.AssessmentType.DIFFERENTIATED_CREDIT,
                                    Grade.GOOD);
                        }),
                scenario("Scholarship is unavailable with grade below four",
                        StudentRecord.StudyForm.PAID, 2, 2,
                        3.5, false, false, false,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.GOOD);
                            add(record, 2, "Физика",
                                    Subject.AssessmentType.EXAM,
                                    Grade.SATISFACTORY);
                        }),
                scenario("Red diploma is impossible with final grade below four",
                        StudentRecord.StudyForm.BUDGET, 1, 1,
                        4.96, false, false, false,
                        record -> {
                            addMany(record, 1, "Дифференцированный зачёт ",
                                    Subject.AssessmentType.DIFFERENTIATED_CREDIT,
                                    Grade.EXCELLENT, 35);
                            addMany(record, 1, "Экзамен — отлично ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.EXCELLENT, 18);
                            add(record, 1, "Последний экзамен",
                                    Subject.AssessmentType.EXAM,
                                    Grade.SATISFACTORY);
                            record.addQualificationWorkGrade(Grade.EXCELLENT);
                        }),
                scenario("Red diploma requires excellent qualification work",
                        StudentRecord.StudyForm.BUDGET, 1, 1,
                        4.76, false, false, true,
                        record -> {
                            addMany(record, 1, "Дифференцированный зачёт — отлично ",
                                    Subject.AssessmentType.DIFFERENTIATED_CREDIT,
                                    Grade.EXCELLENT, 30);
                            addMany(record, 1, "Дифференцированный зачёт — хорошо ",
                                    Subject.AssessmentType.DIFFERENTIATED_CREDIT,
                                    Grade.GOOD, 5);
                            addMany(record, 1, "Экзамен — отлично ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.EXCELLENT, 11);
                            addMany(record, 1, "Экзамен — хорошо ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.GOOD, 8);
                            record.addQualificationWorkGrade(Grade.GOOD);
                        }),
                scenario("Fail in ordinary credit does not affect average",
                        StudentRecord.StudyForm.PAID, 2, 2,
                        5.0, false, false, false,
                        record -> {
                            addMany(record, 1, "Дифференцированный зачёт ",
                                    Subject.AssessmentType.DIFFERENTIATED_CREDIT,
                                    Grade.EXCELLENT, 35);
                            addMany(record, 1, "Экзамен ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.EXCELLENT, 19);
                            add(record, 2, "Физкультура",
                                    Subject.AssessmentType.CREDIT,
                                    Grade.FAIL);
                            record.addQualificationWorkGrade(Grade.EXCELLENT);
                        }),
                scenario("Fail in graded subject affects all four results",
                        StudentRecord.StudyForm.PAID, 2, 2,
                        3.5, false, false, false,
                        record -> {
                            add(record, 1, "Математический анализ",
                                    Subject.AssessmentType.EXAM,
                                    Grade.FAIL);
                            add(record, 2, "Физика",
                                    Subject.AssessmentType.EXAM,
                                    Grade.EXCELLENT);
                        }),
                scenario("Red diploma is possible at minimum excellent grade ratio",
                        StudentRecord.StudyForm.BUDGET, 8, 8,
                        4.76, false, true, true,
                        record -> addFullStudyPlan(
                                record,
                                grades(35, Grade.GOOD, 30),
                                grades(19, Grade.GOOD, 11),
                                grades(7, Grade.PASS),
                                Grade.EXCELLENT
                        )),
                scenario("Red diploma is impossible below minimum excellent grade ratio",
                        StudentRecord.StudyForm.BUDGET, 8, 8,
                        4.74, false, false, true,
                        record -> addFullStudyPlan(
                                record,
                                grades(35, Grade.GOOD, 29),
                                grades(19, Grade.GOOD, 11),
                                grades(7, Grade.PASS),
                                Grade.EXCELLENT
                        )),
                scenario("Fail in last ordinary credit prevents transfer and red diploma",
                        StudentRecord.StudyForm.PAID, 8, 8,
                        5.0, false, false, false,
                        record -> {
                            Grade[] credits = grades(7, Grade.PASS);
                            credits[6] = Grade.FAIL;
                            addFullStudyPlan(
                                    record,
                                    grades(35, Grade.EXCELLENT, 35),
                                    grades(19, Grade.EXCELLENT, 19),
                                    credits,
                                    Grade.EXCELLENT
                            );
                        }
                )
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("possibilityScenarios")
    void studentRecordPossibilities(
            String name,
            StudentRecord record,
            double expectedAverage,
            boolean expectedTransfer,
            boolean expectedRedDiploma,
            boolean expectedScholarship
    ) {
        assertAll(
                name,
                () -> assertEquals(expectedAverage, record.getAverageScore(), EPS),
                () -> assertEquals(expectedTransfer, record.canTransferToBudget()),
                () -> assertEquals(expectedRedDiploma, record.canGetRedDiploma()),
                () -> assertEquals(expectedScholarship, record.canGetIncreasedScholarship())
        );
    }

    @Test
    void transferAndScholarshipRequireConfiguredCurrentSemester() {
        StudentRecord record = new StudentRecord(StudentRecord.StudyForm.PAID);
        record.addSemester();
        assertEquals(0.0, record.getAverageScore(), EPS);
        assertThrows(IllegalStateException.class, record::canTransferToBudget);
        assertTrue(record.canGetRedDiploma());
        assertThrows(IllegalStateException.class, record::canGetIncreasedScholarship);
    }
}