package edu.hope.cs.csci392.imdb.controllers;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.hope.cs.csci392.imdb.services.GenreService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;


@RestController()
@RequestMapping("tests")
public class TestsController {
    @Autowired
    GenreService genreService;

    @GetMapping("genres")
    public ResponseEntity<Object> getAllGenres()  {
        List<String> allGenres;
        try {
            allGenres = genreService.findGenres();
            return ResponseEntity.ok(Map.of("genres", allGenres));
            // return ResponseEntity.ok(allGenres);

        } catch (SQLException e) {
           return ResponseEntity.status(500)
           .body(Arrays.asList("An exception occurred while retrieving genres: " + e.getMessage()));
        }
    }
    
}
