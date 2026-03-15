package edu.hope.cs.csci392.imdb.services;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.hope.cs.csci392.imdb.ConnectionFactory;

@Service
public class MpaaRatingsService {
    @Autowired
    private ConnectionFactory connectionFactory;

    	/**
	 * Retrieves the list of MPAA ratings from the database.
	 * Only those Ratings that
	 * <ul> 
	 *   <li><strong>don't start with TV</strong></li>
	 *   <li>aren't the strings	<em>Unrated</em> and <em>Not Rated</em></li>
	 *   <li>have <strong>at least 1000 movies</strong> that have been made since 1970</li>
	 * </ul>
	 * should be included in the list.
	 * <p>
	 * The list should be sorted by the sort_order field found in the mpaa_ratings
	 * table.
	 * </p>
	 * @throws SQLException if an exception occurs connecting to the DB,
	 * or in processing the results 
	 */
	public List<String> findMPAARatings() throws SQLException {
		ArrayList<String> ratings = new ArrayList<String>();
		try(Connection conn = connectionFactory.getConnection();
			Statement stmt = conn.createStatement();){
			
			String sql = """
					with not_tv_or_unrated as (select * from imdb.movies 
						where mpaa_rating not like 'TV%'
						and mpaa_rating not in ('Unrated','Not Rated')),

						normal_ratings as (select distinct mpaa_rating from not_tv_or_unrated 
							where mpaa_rating in (select mpaa_rating from not_tv_or_unrated 
							where year_released >= 1970
							group by mpaa_rating 
							having count(*) >= 1000
							))

						select mpaa_rating
						from normal_ratings nr 
						join imdb.mpaa_ratings mr on nr.mpaa_rating = mr.rating
						order by mr.sort_order 
					""";
			ResultSet results = stmt.executeQuery(sql);

			while(results.next())
				ratings.add(results.getString("mpaa_rating"));
		}
		return ratings;
	}
}
