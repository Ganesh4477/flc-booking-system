package com.flc.util;

import com.flc.model.Day;
import com.flc.model.Exercise;
import com.flc.model.Lesson;
import com.flc.model.Member;
import com.flc.model.Timeslot;
import com.flc.repository.ExerciseRepository;
import com.flc.repository.LessonRepository;
import com.flc.repository.MemberRepository;
import com.flc.service.BookingService;
import com.flc.service.ReviewService;

public final class DataSeeder {

    private DataSeeder() {
    }

    public static void seedExercises(ExerciseRepository exerciseRepository) {
        exerciseRepository.save(new Exercise("Yoga", 8.50));
        exerciseRepository.save(new Exercise("Zumba", 9.00));
        exerciseRepository.save(new Exercise("Aquacise", 10.50));
        exerciseRepository.save(new Exercise("Box Fit", 11.00));
        exerciseRepository.save(new Exercise("Body Blitz", 9.75));
    }

    public static void seedMembers(MemberRepository memberRepository) {
        memberRepository.save(new Member("M001", "Alice Johnson", "alice@example.com"));
        memberRepository.save(new Member("M002", "Bob Smith", "bob@example.com"));
        memberRepository.save(new Member("M003", "Carol Davis", "carol@example.com"));
        memberRepository.save(new Member("M004", "David Wilson", "david@example.com"));
        memberRepository.save(new Member("M005", "Emma Brown", "emma@example.com"));
        memberRepository.save(new Member("M006", "Frank Miller", "frank@example.com"));
        memberRepository.save(new Member("M007", "Grace Lee", "grace@example.com"));
        memberRepository.save(new Member("M008", "Henry Taylor", "henry@example.com"));
        memberRepository.save(new Member("M009", "Isla Clark", "isla@example.com"));
        memberRepository.save(new Member("M010", "Jack Martin", "jack@example.com"));
    }

    public static void seedLessons(LessonRepository lessonRepository, ExerciseRepository exerciseRepository) {
        Exercise yoga = exerciseRepository.getById("Yoga");
        Exercise zumba = exerciseRepository.getById("Zumba");
        Exercise aquacise = exerciseRepository.getById("Aquacise");
        Exercise boxFit = exerciseRepository.getById("Box Fit");
        Exercise bodyBlitz = exerciseRepository.getById("Body Blitz");

        Exercise[] satMorning = {yoga, zumba, aquacise, boxFit, bodyBlitz, yoga, zumba, aquacise};
        Exercise[] satAfternoon = {zumba, aquacise, boxFit, bodyBlitz, yoga, zumba, aquacise, boxFit};
        Exercise[] satEvening = {aquacise, boxFit, bodyBlitz, yoga, zumba, aquacise, boxFit, bodyBlitz};
        Exercise[] sunMorning = {boxFit, bodyBlitz, yoga, zumba, aquacise, boxFit, bodyBlitz, yoga};
        Exercise[] sunAfternoon = {bodyBlitz, yoga, zumba, aquacise, boxFit, bodyBlitz, yoga, zumba};
        Exercise[] sunEvening = {yoga, zumba, aquacise, boxFit, bodyBlitz, yoga, zumba, aquacise};

        int lessonCounter = 1;
        for (int weekend = 1; weekend <= 8; weekend++) {
            lessonRepository.save(buildLesson(lessonCounter++, satMorning[weekend - 1], Day.SATURDAY, Timeslot.MORNING, weekend));
            lessonRepository.save(buildLesson(lessonCounter++, satAfternoon[weekend - 1], Day.SATURDAY, Timeslot.AFTERNOON, weekend));
            lessonRepository.save(buildLesson(lessonCounter++, satEvening[weekend - 1], Day.SATURDAY, Timeslot.EVENING, weekend));
            lessonRepository.save(buildLesson(lessonCounter++, sunMorning[weekend - 1], Day.SUNDAY, Timeslot.MORNING, weekend));
            lessonRepository.save(buildLesson(lessonCounter++, sunAfternoon[weekend - 1], Day.SUNDAY, Timeslot.AFTERNOON, weekend));
            lessonRepository.save(buildLesson(lessonCounter++, sunEvening[weekend - 1], Day.SUNDAY, Timeslot.EVENING, weekend));
        }
    }

    private static Lesson buildLesson(int counter, Exercise exercise, Day day, Timeslot slot, int weekend) {
        String id = String.format("L%03d", counter);
        return new Lesson(id, exercise, day, slot, weekend);
    }

    public static void seedBookingsAndReviews(BookingService bookingService, ReviewService reviewService) {
        String[][] bookings = {
                {"M001", "L001"}, {"M002", "L001"}, {"M003", "L001"},
                {"M004", "L002"}, {"M005", "L002"},
                {"M006", "L003"}, {"M007", "L003"}, {"M008", "L003"}, {"M009", "L003"},
                {"M001", "L004"}, {"M002", "L004"},
                {"M003", "L005"}, {"M004", "L005"}, {"M005", "L005"},
                {"M006", "L006"}, {"M007", "L006"},

                {"M008", "L007"}, {"M009", "L007"}, {"M010", "L007"},
                {"M001", "L008"}, {"M002", "L008"},
                {"M003", "L009"}, {"M004", "L009"},
                {"M005", "L010"}, {"M006", "L010"},
                {"M007", "L011"}, {"M008", "L011"},
                {"M009", "L012"}, {"M010", "L012"},

                {"M001", "L013"}, {"M002", "L013"},
                {"M003", "L014"}, {"M004", "L014"},
                {"M005", "L019"}, {"M006", "L019"},
                {"M007", "L025"}, {"M008", "L025"},
                {"M009", "L031"}, {"M010", "L031"}
        };
        for (String[] b : bookings) {
            bookingService.book(b[0], b[1]);
        }

        Object[][] reviews = {
                {"M001", "L001", 5, "Fantastic yoga session, felt rejuvenated."},
                {"M002", "L001", 4, "Good pace, instructor was clear."},
                {"M003", "L001", 5, "Loved it, calm and energising."},
                {"M004", "L002", 4, "Enjoyed the Zumba energy."},
                {"M005", "L002", 3, "Was ok, a bit crowded."},
                {"M006", "L003", 5, "Aquacise was refreshing."},
                {"M007", "L003", 4, "Great workout in the pool."},
                {"M008", "L003", 3, "Felt average today."},
                {"M009", "L003", 5, "Instructor was brilliant."},
                {"M001", "L004", 4, "Box Fit really challenged me."},
                {"M002", "L004", 5, "Amazing cardio session."},
                {"M003", "L005", 4, "Body Blitz was tough but fun."},
                {"M004", "L005", 2, "A bit too intense for me."},
                {"M005", "L005", 5, "Loved every minute."},
                {"M006", "L006", 4, "Solid yoga flow."},
                {"M007", "L006", 3, "Ok class, room was warm."},
                {"M008", "L007", 5, "Zumba never disappoints!"},
                {"M009", "L007", 4, "Great music and moves."},
                {"M010", "L007", 5, "Best class this month."},
                {"M001", "L008", 3, "Aquacise alright, wanted more intensity."},
                {"M002", "L008", 4, "Good water workout."},
                {"M003", "L009", 5, "Crushed it at Box Fit."},
                {"M004", "L009", 4, "Instructor explained well."}
        };
        for (Object[] r : reviews) {
            reviewService.addReview((String) r[0], (String) r[1], (int) r[2], (String) r[3]);
        }
    }

    public static void seedAll(ExerciseRepository exerciseRepository,
                               MemberRepository memberRepository,
                               LessonRepository lessonRepository,
                               BookingService bookingService,
                               ReviewService reviewService) {
        seedExercises(exerciseRepository);
        seedMembers(memberRepository);
        seedLessons(lessonRepository, exerciseRepository);
        seedBookingsAndReviews(bookingService, reviewService);
    }
}
