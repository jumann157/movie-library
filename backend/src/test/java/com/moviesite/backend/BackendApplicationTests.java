package com.moviesite.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.moviesite.backend.entity.User;
import com.moviesite.backend.exceptions.MovieNotFoundException;
import com.moviesite.backend.models.MovieDTO;
import com.moviesite.backend.models.MovieLibraryDTO;
import com.moviesite.backend.services.MovieService;
import com.moviesite.backend.services.UserMovieService;
import com.moviesite.backend.services.UserService;

// Runs against an in-memory H2 database, so no MySQL or real TMDB key is needed.
@SpringBootTest(properties = {
	"spring.datasource.url=jdbc:h2:mem:testdb",
	"spring.jpa.hibernate.ddl-auto=create-drop",
	"tmdb.api.key=test-key"
})
class BackendApplicationTests {

	@Autowired MovieService movieService;
	@Autowired UserMovieService userMovieService;
	@Autowired UserService userService;

	@Test
	void contextLoads() {
	}

	@Test
	void ratingCommentAndWatchedAreSavedAndLoaded() {
		User user = userService.getUser("abc123");
		MovieDTO dto = new MovieDTO("Test Movie", "/poster.jpg", ""); // no release date
		dto.setId(999001);
		movieService.checkDuplicates(dto);
		userMovieService.checkUserMovieDuplicates(user, movieService.getMovie(999001));

		MovieLibraryDTO before = findInLibrary(user, 999001);
		assertNull(before.getRating());
		assertNull(before.getReleaseDate());
		assertFalse(before.isWatched());

		userMovieService.saveUserMovieRatingAndComments(user, 999001, 4, "Loved it");
		userMovieService.setWatched(user, 999001, true);

		MovieLibraryDTO after = findInLibrary(user, 999001);
		assertEquals(4, after.getRating());
		assertEquals("Loved it", after.getComment());
		assertTrue(after.isWatched());

		// 0 clears the rating
		userMovieService.saveUserMovieRatingAndComments(user, 999001, 0, "Loved it");
		assertNull(findInLibrary(user, 999001).getRating());
	}

	@Test
	void getMovieThrowsWhenTmdbIdWasNeverSaved() {
		assertThrows(MovieNotFoundException.class, () -> movieService.getMovie(123456789));
	}

	@Test
	void ratingAMovieNotInTheLibraryThrows() {
		User user = userService.getUser("abc123");
		assertThrows(MovieNotFoundException.class,
			() -> userMovieService.saveUserMovieRatingAndComments(user, 123456789, 3, "x"));
	}

	private MovieLibraryDTO findInLibrary(User user, int tmdbId) {
		List<MovieLibraryDTO> library = userMovieService.getUserLibrary(user);
		return library.stream().filter(m -> m.getTmdbId() == tmdbId).findFirst().orElseThrow();
	}
}
