package rs.ac.bg.etf.sab;

import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;
import rs.ac.bg.etf.sab.operations.*;
import rs.ac.bg.etf.sab.student.*;
import rs.ac.bg.etf.sab.tests.PublicModuleTest;
import rs.ac.bg.etf.sab.tests.TestHandler;
import rs.ac.bg.etf.sab.tests.TestRunner;

public class StudentMain {
    public static void main(String[] args) throws Exception {
// Uncomment and change fallowing lines
        GeneralOperations generalOperations = new gl210493_GeneralOperations();
        GenresOperations genresOperations = new gl210493_GenresOperations();
        MoviesOperations moviesOperations = new gl210493_MoviesOperations();
        RatingsOperations ratingsOperation = new gl210493_RatingsOperations();
        TagsOperations tagsOperations = new gl210493_TagsOperations();
        UsersOperations usersOperations = new gl210493_UsersOperations();
        WatchlistsOperations watchlistsOperations = new gl210493_WatchlistsOperations();

        TestHandler.createInstance(
                genresOperations,
                moviesOperations,
                ratingsOperation,
                tagsOperations,
                usersOperations,
                watchlistsOperations,
                generalOperations);

        TestRunner.runTests();
        /*
        Result result = JUnitCore.runClasses(PublicModuleTest.class);

        for (Failure failure : result.getFailures()) {
            System.out.println("Test failed: " + failure.getTestHeader());
            System.out.println("Reason: " + failure.getMessage());
            System.out.println("Trace: " + failure.getTrace());
        }

        System.out.println("Successful: " + result.getRunCount());
        System.out.println("Failed: " + result.getFailureCount());

         */
    }
}