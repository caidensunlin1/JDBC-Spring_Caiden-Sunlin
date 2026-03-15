package edu.hope.cs.csci392.imdb.services;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Year;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.hope.cs.csci392.imdb.ConnectionFactory;
import edu.hope.cs.csci392.imdb.Database;

import edu.hope.cs.csci392.imdb.model.Movie;
import edu.hope.cs.csci392.imdb.model.Principal;
import edu.hope.cs.csci392.imdb.model.Role;

@Service
public class MovieService {
	public enum SearchType {
		ALL, ANY
	}	
    
    @Autowired
    private ConnectionFactory connectionFactory;
   

    /**
	 * Finds the movies that match the given conditions.  All conditions
	 * are combined using AND.
	 * @param movieTitle the title of the movie(s) to be located, or an
	 * empty string if title should not be included as part of the criteria
	 * @param year the year the movie was made, or -1 if year should not be
	 * included as part of the criteria
	 * @param runningTimeComparator a string indicating the type of comparison
	 * to be used for the running time.  This string can be used directly in
	 * the SQL query
	 * @param runningTimeValue the running time of the movie(s) to be located,
	 * or -1 if running time should not be included as part of the criteria
	 * @param mpaaRating the MPAA Rating of the movie to find, or an empty 
	 * string if the MPAA Rating should not be included as part of the criteria
	 * @param minimumIMDBRating the minimum value for the movie's IMDB rating 
	 * to be included in the result, or -1 if IMDBRating should not be included 
	 * as part of the criteria 
	 * @param genres a set of genres used to filter the movies in the results
	 * @param genreSearchType indicates the way the specified genre restrictions 
	 * should be combined; a value of <code>SearchType.all</code> indicates 
	 * that movies must match <strong>all</strong> the genres in <code>genres</code>, 
	 * while a value of <code>SearchType.any</code> indicates that movies 
	 * must match <strong>at least one</strong> of the genres in <code>genres</code>
	 * @param people a set of people who were principals in the movies associated 
	 * with a specific category.  The <code>Principal</code> record contains  
	 * the person's full name, and the category associated with their part in the movie
	 * @param peopleSearchType indicates the way the specified people restrictions 
	 * should be combined; a value of <code>SearchType.all</code> indicates 
	 * that <strong>all</strong> the people in <code>people</code> must have been
	 * a principal in a movie, while a value of <code>SearchType.any</code> indicates that  
	 * <strong>at least one</strong> of the people in <code>people</code> must have 
	 * been a principal in a movie
	 * @return a List of Movie objects representing the movie(s) matching the
	 * specified conditions
	 * @throws SQLException if an exception occurs connecting to the DB,
	 * or in processing the results
	 */
	public List<Movie> findMovies (
		String movieTitle, int year, String runningTimeComparator, 
		int runningTimeValue, String mpaaRating, float minimumIMDBRating,
		SearchType genreSearchType, List<String> genres, SearchType peopleSearchType, List<Principal> people
	) throws SQLException {
		StringBuilder initalSQL = new StringBuilder("""
			select * from imdb.movies
			where 1=1 """);

		List<Object> userInputs = new ArrayList<>();

		String userSQL = addToQueryBaseOnUserInputs(
			movieTitle, year, runningTimeComparator, 
		runningTimeValue, mpaaRating, minimumIMDBRating,
		genreSearchType,genres,peopleSearchType,people,initalSQL,userInputs);


		try(Connection conn = connectionFactory.getConnection();
			PreparedStatement stmt = conn.prepareStatement(userSQL);){

				for(int i =0; i < userInputs.size(); i++)
					stmt.setObject(i +1, userInputs.get(i));

				ResultSet results = stmt.executeQuery();
				List<Movie> movies = new ArrayList<Movie>();

				String movieGenreSQL ="select genre from imdb.movie_genres where title_id = ?";
				PreparedStatement genrePreperation = conn.prepareStatement(movieGenreSQL);

				while (results.next()) {
					// Run the query to get the genres for the current movie
					String titleID = results.getString("title_id");
					List<String> movieGenres = new ArrayList<String>();
					genrePreperation.setString(1, titleID);
					ResultSet genreResults = genrePreperation.executeQuery();

					while(genreResults.next())
						  movieGenres.add(genreResults.getString("genre"));

					// Make the invidual movie 
					Movie movie = new Movie();
					movie
					.setTitle(results.getString("title"))
					.setYearReleased(results.getInt("year_released"))
					.setMpaaRating(results.getString("mpaa_rating"))
					.setImdbRating(results.getFloat("imdb_rating"))
					.setRunningTimeInMinutes(results.getInt("running_time_in_minutes"))
					.setNumberOfRatings(results.getInt("imdb_number_ratings"))
					.setPrimaryGenre(results.getString("primary_genre"))
					.setGenres(movieGenres);
					movies.add(movie);
				}

				return movies;
		}
	}

	
	/**
	 * Concatiantes the user inputs to the query output.
	 * @param movieTitle
	 * @param year
	 * @param runningTimeComparator
	 * @param runningTimeValue
	 * @param mpaaRating
	 * @param minimumIMDBRating
	 * @param initalSQL
	 * @return
	 */
	public String addToQueryBaseOnUserInputs
	(String movieTitle, int year, String runningTimeComparator, 
	int runningTimeValue, String mpaaRating, 
	float minimumIMDBRating, SearchType genreSearchType, 
	List<String> genres,SearchType peopleSearchType, List<Principal> people,
	StringBuilder initalSQL,List<Object> userInputs){

			// Step 1)
			if(movieTitle != ""){
				initalSQL.append(" and title = ?");
				userInputs.add(movieTitle);
			}
			if(year != -1){
				initalSQL.append(" and year_released = ?");
				userInputs.add(year);
			}
			if(mpaaRating != ""){
				initalSQL.append(" and mpaa_rating = ?");
				userInputs.add(mpaaRating);
			}
			if(minimumIMDBRating != -1){
				initalSQL.append(" and imdb_rating >= ?");
				userInputs.add(minimumIMDBRating);
			}
			
			// Step 2) 
			if( runningTimeValue != -1){
				initalSQL.append(" and running_time_in_minutes ")
						.append(runningTimeComparator)
						.append(" ?");
				userInputs.add(runningTimeValue);
			}

			// step 3) 
			if(genreSearchType == genreSearchType.ALL){
				for(String genre: genres){
					initalSQL.append("""
						 and ? in (
							select genre
							from imdb.movie_genres
							where movies.title_id = movie_genres.title_id
						)""");
					userInputs.add(genre);
				}
			} // step 4
			else if(genreSearchType == genreSearchType.ANY && !genres.isEmpty()){
					String firstGenre = genres.remove(0);

					initalSQL.append("""
						 and (? in (
							select genre
							from imdb.movie_genres
							where movies.title_id = movie_genres.title_id
						)
						""");
					userInputs.add(firstGenre);
					
				for(String genre: genres){
					initalSQL.append("""
						 or ? in (
							select genre
							from imdb.movie_genres
							where movies.title_id = movie_genres.title_id
						)""");
					userInputs.add(genre);
				}
					
				initalSQL.append(")"); // for ending the parenthesis to incircle or conditions. 
			}
	
			//5) 
			if(peopleSearchType == peopleSearchType.ALL){
				for(Principal pr: people){	
					String name = pr.personName(), category = pr.category();
						initalSQL.append(
						"""
						 and (
						  ? in  (select full_name from 
							imdb.principals pr
							join imdb.people pl on pl.person_id = pr.person_id 
							where pr.title_id = imdb.movies.title_id 
							and pr.category = ?) 
						)""");

					userInputs.add(name); userInputs.add(category);
				}
				
			}
			else if(peopleSearchType == peopleSearchType.ANY && !people.isEmpty()){
				Principal firstPerson = people.remove(0);
				String name = firstPerson.personName(), category = firstPerson.category();
				
				initalSQL.append(
						"""
						 and ((
						  ? in  (select full_name from 
							imdb.principals pr
							join imdb.people pl on pl.person_id = pr.person_id 
							where pr.title_id = imdb.movies.title_id 
							and pr.category = ?) 
						)""");

				userInputs.add(name); userInputs.add(category);
				for(Principal pr: people){	
					name = pr.personName();category = pr.category();
						initalSQL.append(
						"""
						 or (
						  ? in  (select full_name from 
							imdb.principals pr
							join imdb.people pl on pl.person_id = pr.person_id 
							where pr.title_id = imdb.movies.title_id 
							and pr.category = ?) 
						)""");

					userInputs.add(name); userInputs.add(category);
				}
				initalSQL.append(")");
			}
			
			return initalSQL.toString();
	}
    


	/**
	 * Retrieves a list consisting of consecutive years between the <strong>earliest</strong>
	 * and <strong>latest</strong> years for which there are movies in the database. 
	 * @return an ArrayList of integers representing the years for which movies have been made,
	 * in descending order by year
	 * @throws SQLException if an error occurs connecting to the database or processing the 
	 * rows that it is returning
	 */
	public List<Integer> getMovieYears() throws SQLException {
		List<Integer> possibleYears = new ArrayList<Integer>();		
		int minYear=0,maxYear =0;
		try(Connection conn = connectionFactory.getConnection();
			Statement stmt = conn.createStatement()){
			
			String sqlMin = "select min(year_released) as min_year from imdb.movies";
			ResultSet result1 = stmt.executeQuery(sqlMin);
			result1.next();
			minYear= result1.getInt("min_year");

			String sqlMax = "select max(year_released) as max_year from imdb.movies";
			ResultSet result2 = stmt.executeQuery(sqlMax);
			result2.next();
			maxYear =result2.getInt("max_year");
		}
		for (int i = maxYear; i > minYear; i--) {
			possibleYears.add(i);
		}

		return possibleYears;
	}

    /**
	 * Finds the cast of a given movie
	 * @param movie the movie to search for
	 * @return a List of Role objects representing the roles in the
	 * specified movie
	 * @throws SQLException if an exception occurs connecting to the DB,
	 * or in processing the results
	 */
	public List<Role> findRolesInMovie (Movie movie) throws SQLException {
		ArrayList<Role> roles = new ArrayList<Role> ();
		if (movie.getTitleId() == Database.sleepless.getTitleId()) {
			roles.add (Database.hanksSleepless);
			roles.add (Database.ryanSleepless);
		}
		
		if (movie.getTitleId() == Database.mail.getTitleId()) {
			roles.add (Database.hanksMail);
			roles.add (Database.ryanMail);
		}
		
		return roles;
	}

	/**
	 * Finds a given movie based on Title ID
	 * @param titleID the ID to search for
	 * @return the movie with the given ID, or null if none can be found
	 * @throws SQLException if an exception occurs connecting to the DB,
	 * or in processing the results
	 */
	public Movie findMovieByID (String titleID) throws SQLException {
		String sql = """
				select * from imdb.movies m
				left join imdb.movie_genres mg 
				on m.title_id = mg.title_id  
				where m.title_id = ?
				""";
		try(Connection conn = connectionFactory.getConnection();
			PreparedStatement stmt = conn.prepareStatement(sql)){
			stmt.setString(1, titleID);
			ResultSet results = stmt.executeQuery();

			List<String> genres = new ArrayList<>();
			boolean first = true; 
			Movie movie = new Movie();
			while(results.next()){
				genres.add(results.getString("genre"));
				if (first) {
					movie
					.setTitle(results.getString("title"))
					.setYearReleased(results.getInt("year_released"))
					.setRunningTimeInMinutes(results.getInt("running_time_in_minutes"))
					.setPrimaryGenre(results.getString("primary_genre"))
					.setMpaaRating(results.getString("mpaa_rating"))
					.setImdbRating(results.getFloat("imdb_rating"))
					.setNumberOfRatings(results.getInt("imdb_number_ratings"));
				}
				first = false;
			}
			if(movie.getTitle() != null){
				movie.setGenres(genres);
				return movie;
			}

			return null;
		}
	}
}