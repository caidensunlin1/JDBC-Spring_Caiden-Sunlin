package edu.hope.cs.csci392.imdb.services;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.hope.cs.csci392.imdb.ConnectionFactory;
import edu.hope.cs.csci392.imdb.Database;
import edu.hope.cs.csci392.imdb.model.Actor;
import edu.hope.cs.csci392.imdb.model.Role;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

@Service
public class ActorService {
    @Autowired
    private ConnectionFactory connectionFactory;

    /**
	 * Finds a given actor based on Person ID
	 * @param personID the ID to search for
	 * @return the actor with the given ID, or null if none can be found
	 * @throws SQLException if an exception occurs connecting to the DB,
	 * or in processing the results
	 */
	public Actor findActorByID (String personID) throws SQLException {
		String sql = "select * from imdb.people where person_id = ?";
		try(Connection conn = connectionFactory.getConnection();
			PreparedStatement stmt = conn.prepareStatement(sql);){
			stmt.setString(1,personID);
			ResultSet results = stmt.executeQuery();
			if (results.next()){
				Actor actor = new Actor();
				actor
					.setFirstName(results.getString("first_name"))
					.setLastName(results.getString("last_name"))
					.setMiddleName(results.getString("middle_name"))
					.setFullName(results.getString("full_name"))
					.setSuffix(results.getString("suffix"))
					.setBirthYear(results.getInt("birth_year"))
					.setDeathYear(results.getInt("death_year"));
				return actor;
			}
			return null;
		} 
	}
	
    /**
	 * Finds the actors that match the given conditions.  Only those 
	 * parameters that have non-empty values are included in the query.  
	 * Those parameters that are included are combined using AND.
	 * @param firstName the first name of the actor(s) to locate, or the empty string 
	 * if firstName should not be included in the query
	 * @param lastName the last name of the actor(s) to locate, or the empty string
	 * if lastName should not be included in the query
	 * @param birthYear the year when the actor(s) to locate were born, or -1 if
	 * birthYear should not be included in the query
	 * @param deathYear the year when the actor(s) to locate died, or -1 if
	 * deathYear should not be included in the query
	 * @return a List of Actor objects representing the actor(s) matching the
	 * specified conditions
	 * @throws SQLException if an exception occurs connecting to the DB,
	 * or in processing the results 
	 */
	public List<Actor> findActors (
		String firstName, String lastName,
		int birthYear, int deathYear
	) throws SQLException
	{		

		StringBuilder initalSQL = new StringBuilder(
				"""
				select * from imdb.people 
				where 1=1""");
		

		List<Object> userInputs = new ArrayList<>();

		String userSQL = addToQueryBasedOnInputs(firstName,lastName,
		birthYear,deathYear,initalSQL,userInputs);

		try(Connection conn = connectionFactory.getConnection();
			PreparedStatement stmt = conn.prepareStatement(userSQL);){


			for (int i =0; i <userInputs.size(); i++)
				stmt.setObject(i+1, userInputs.get(i));
		
		ResultSet results = stmt.executeQuery();
		List<Actor> actors = new ArrayList<Actor>();
		
		while(results.next()){
			Actor actor = new Actor();
			actor
				.setFirstName(results.getString("first_name"))
				.setLastName(results.getString("last_name"))
				.setBirthYear(results.getInt("birth_year"))
				.setDeathYear(results.getInt("death_year"))
				.setFullName(results.getString("full_name"));
			actors.add(actor);
		}
		return actors;
	}
	}

	public String addToQueryBasedOnInputs(String firstName, String lastName,
		int birthYear, int deathYear, StringBuilder initalSQl, List<Object> userInputs){

			if(firstName != "") {
				initalSQl.append(" and first_name = ?");
				userInputs.add(firstName);
			}
			if(lastName != ""){
				initalSQl.append(" and last_name = ?");
				userInputs.add(lastName);
			}
			if(birthYear != -1){
				initalSQl.append(" and birth_year = ?");
				userInputs.add(birthYear);
			}
			if(deathYear != -1){
				initalSQl.append(" and death_year = ?");
				userInputs.add(deathYear);

			}

			return initalSQl.toString();
	}

	/**
	 *  Adds a new person to the <strong>imdb.People</strong> table. 
	 *  The PersonID attribute for the new person should be in the form 
	 *  nm#######, where ####### is computed as one more than the largest 
	 *  value currently existing in the imdb.People table.  The largest original
	 *  PersonID value in the database is <strong>nm9993693</strong>.
	 *  @param fullName the person's full name, or null if the value shouldn't be set
	 *  @param firstName the person's first name, or null if the value shouldn't be set
	 *  @param middleName the person's middle name, or null if the value shouldn't be set
	 *  @param lastName the person's last name, or null if the value shouldn't be set
	 *  @param suffix the name's suffix (e.g. Jr or II), or null if the value shouldn't be set
	 *  @param birthYear the year the person was born, or -1 if the value in
	 *  the database should be null
	 *  @param deathYear the year the person died, or -1 if the value in the
	 *  database should be null
	 *  @throws SQLException if an exception occurs adding the new person 
	 *  to the database
	 */
	public Actor addPerson ( 
		String fullName, String firstName, String middleName, 
		String lastName, String suffix, int birthYear, int deathYear
	) throws SQLException {
		Actor fakeActor = new Actor("xnm0000000", firstName, middleName, lastName, suffix, fullName, birthYear, deathYear);
		return fakeActor;
	}

	/**
	 * Finds all the roles played by an actor.
	 * @param actor the actor to search for
	 * @return a List of Role objects representing the roles played by the
	 * specified actor
	 * @throws SQLException if an exception occurs connecting to the DB,
	 * or in processing the results
	 */
	public List<Role> findMoviesForActor (Actor actor) throws SQLException {
		ArrayList<Role> roles = new ArrayList<Role> ();
		
		if (actor.getPersonID().equals(Database.hanks.getPersonID())) {
			roles.add (Database.hanksSleepless);
			roles.add (Database.hanksMail);
		}
		
		if (actor.getPersonID().equals(Database.ryan.getPersonID())) {
			roles.add (Database.ryanSleepless);
			roles.add (Database.ryanMail);
		}				
		return roles;
	}
}
