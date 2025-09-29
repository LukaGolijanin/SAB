package rs.ac.bg.etf.sab;

import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;

import rs.ac.bg.etf.sab.operations.*;
import rs.ac.bg.etf.sab.student.*;
import rs.ac.bg.etf.sab.tests.*;

public class DebugMain {
    public static void main(String[] args) {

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


    }
}