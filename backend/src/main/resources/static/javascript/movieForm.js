const blurOverlay = document.querySelector(".blur-background");
const movieFormOne = document.querySelector(".movie-form.first");
const movieFormTwo = document.querySelector(".movie-form.second");
const descriptionMenu = document.querySelector("#description-side-menu");
const movieCard = document.querySelectorAll(".movie-card");
const libraryContainer = document.getElementById("library-container");
const ratingContainer = document.getElementById("star-ratings");
const stars = ratingContainer.querySelectorAll('i');
const BASE_URL = 'http://localhost:8080';
const TMDB_IMAGE_URL = 'https://image.tmdb.org/t/p/w500/';

document.addEventListener('DOMContentLoaded', async () => {
    const data = await loadLibraryFromDb();
    loadUiLibrary(data);
});

//@ First User Step
// Event listener for the + button
const addButton = document.querySelector("#button-container button");
addButton.addEventListener('click',  e => {
    blurOverlay.style.display = "block";
    movieFormOne.style.display = "block";
    movieFormTwo.style.display = "none";
    addButton.style.display = "none";
    resultsContainer.style.display = "none";
    let inputForm = document.querySelectorAll(".movie-form input");
    inputForm.forEach(input => {
        input.value = "";
    });
    // testDisplay();
});

// Event listener to get to the second page of the form
const movieForm = document.getElementById("manual-movie-form");
movieForm.addEventListener('submit', e => {
    e.preventDefault();
    movieFormOne.style.display = "none";
    movieFormTwo.style.display = "block";
    const circle = document.querySelector(".movie-form.second .progress-circle.second");
    circle.style.backgroundColor = "#20285b";
});

// Event listener to close the form
const formCloseIcon = document.querySelectorAll(".movie-form .fa-circle-xmark");
formCloseIcon.forEach(icon => {
    icon.addEventListener('click', e => {
        closeForm();
    });
});

// Opens movie description sidebar
console.log(movieCard);
console.log(libraryContainer);

libraryContainer.addEventListener('click', e => {
    const cardClicked = e.target.closest(".movie-card");
    if(cardClicked) {
        let movieId = cardClicked.dataset.tmdbId;
        showOrHideDescriptionMenu(movieId);
    }
});

//@ User Step - Description Menu: Open Description Menu
function openDescriptionMenu(movieId) {
    
    const selectedMovie = libraryContainer.querySelector(`[data-tmdb-id="${movieId}"]`);
    if(!selectedMovie) return;

    // change the description elements to match the movie's details
    descriptionMenu.querySelector("img").src = TMDB_IMAGE_URL.concat(selectedMovie.dataset.posterPath);
    descriptionMenu.querySelector("img").setAttribute("data-tmdb-id", movieId);
    descriptionMenu.querySelector("h1").innerHTML = selectedMovie.dataset.title;
    descriptionMenu.querySelector("p").innerHTML = selectedMovie.dataset.overview;
}

/**
 * 
 * @param {*} movieId -> the tmdb Id of the movie card the user clicked on (dataset-tmdb-id)
 *  opens the description menu when user clicks a movie
 *  description menu contains details of the movie clicked
 *  can be closed via the minus icon
 */
function showOrHideDescriptionMenu(movieId) {
    openDescriptionMenu(movieId);
    const state = window.getComputedStyle(descriptionMenu).display;

    if (state == "none") {
        descriptionMenu.style.display = "block";
    }
}

// event listen to close descriptionMenu
const descriptionMenuCloseIcon = document.querySelector("#description-side-menu .fa-circle-xmark");
descriptionMenuCloseIcon.addEventListener('click', e => {
    descriptionMenu.style.display = "none";
    
});

// closes movie form
function closeForm() {
    blurOverlay.style.display = "none";
    movieFormOne.style.display = "none";
    movieFormTwo.style.display = "none";
    addButton.style.display = "block";
}

//@ User Step 2: Search for a movie (via api)
// search button functionality
const searchForm = document.getElementById("search-form");
const searchInput = searchForm.querySelector("input");
const resultsContainer = document.getElementById("search-results");

let allMovies = [];
let currentIndex = 0;
const moviesPerPage = 7;
// fetch results
searchForm.addEventListener('submit', async(e) => {
    e.preventDefault();
    
    const query = searchInput.value.trim();
    if(!query) return; // returns nothing if input is empty

    try {
        const response = await fetch(`${BASE_URL}/search?query=${query}`); //gets response object
        if(!response.ok) throw new Error('Failed!');
        const data = await response.json(); // turns it to json
        // console.log(data);

        allMovies = data.results;
        currentIndex = 0;
        displaySearchResults(data); //updates front-end
    } catch(error) {
        console.error('Search failed: ', error);
        resultsContainer.innerHTML = '<p>Search failed. Please try again.</p>'
    }

    searchInput.value = "";
});

//@ User Step 3: displays search results
// display results
//* movieListResult -> the result from the api
//* movieSearchListDisplay -> the ul tag where the results will be displayed
function displaySearchResults(movieListResult) {
    resultsContainer.style.display = "block";
    const movieSearchListDisplay = resultsContainer.querySelector("ul");
    movieSearchListDisplay.innerHTML = "";

    const moviesToShow = movieListResult.results.splice(currentIndex, currentIndex + moviesPerPage);

    for(let i = 0; i < moviesToShow.length; i++) {
        const movie = moviesToShow[i];
        const poster = movie.poster_path 
        ? `<img src="https://image.tmdb.org/t/p/original/${movie.poster_path}" alt="${movie.original_title}"></img>`
        : `<div style="height: 80px; width: 60px; border: 1px solid black"> <p style="margin: 0; font-size: 10px;">Poster not available</p> </div>`;
        movieSearchListDisplay.insertAdjacentHTML('beforeend', 
            // store movie data in data attributes
            `
            <li
            data-tmdb-id="${movie.id}"
            data-title="${movie.original_title}"
            data-overview="${movie.overview || ''}"
            data-poster-path="${movie.poster_path || ''}"
            data-release-date="${movie.release_date || ''}"
            class="movie-results"
            >
            ${poster}
            <p>${movie.original_title} (${movie.release_date})</p>
            </li>
            `
        );
    }
    resultsContainer.style.display = "block";
}

function nextPage() {

}

// user alert that movie is already in library
function displayAlreadyExistsAlertInSearchResults(target) {
    const p = target.querySelector('p');
    p.insertAdjacentHTML('beforeend', '<div class="search-alert">Already exists in your library</div>');
    const alert = document.querySelector('.search-alert');
    // const intervalID = setInterval(() => {fadeOut(alert, intervalID)}, 1000);
}

function fadeOut(element, intervalID) {
    var elementOp = parseFloat(window.getComputedStyle(element).getPropertyValue("opacity"));
    console.log(elementOp);
    if(elementOp > 0) {
        element.style.opacity -= 0.1;
    } else {
        clearInterval(intervalID);
        element.remove();
    }
}

//@ User Step 4: click event on selected movie, then sent to database
// event listener on target movie search result
resultsContainer.addEventListener('click', event => {
const target = event.target.closest("li");
if(target) {
    console.log(target)
    sendMovieToBackend(target); // add it to database
}
});

// create movie card for library
function createMovieCard(movie) {
    // create div
    const movieCard = document.createElement("div");
    movieCard.className = "movie-card";
    movieCard.dataset.tmdbId = movie.tmdbId; //add tmbdb id as data attribute
    movieCard.dataset.title = movie.movieTitle;
    movieCard.dataset.posterPath = movie.posterPath;
    movieCard.dataset.overview = movie.overview;
    movieCard.dataset.releaseDate = movie.releaseDate;

    // add minus icon
    const minusIcon = document.createElement('i');
    minusIcon.className = "fa-solid fa-circle-minus";
    minusIcon.addEventListener('click', () => deleteMovie(movie.tmdbId, movieCard));

    // create img element for poster
    const posterImg = document.createElement('img');
    posterImg.src = `https://image.tmdb.org/t/p/original/${movie.posterPath}`;
    posterImg.alt = movie.movieTitle;
    posterImg.className = "poster";
    
    // append to movieCard
    movieCard.appendChild(minusIcon);
    movieCard.appendChild(posterImg);
    return movieCard;
}

// deletes movie card from library
async function deleteMovie(tmdbId, movie) {
    try {
        const res =  await fetch(`${BASE_URL}/library/delete/${tmdbId}`, {
            method: 'DELETE'
        });
    
        if(res.ok) {
            movie.remove();
        } else {
            console.error("Failed to delete :(");
        }
    } catch (error) {
        console.error('Error: ', error);
    }
}

// loads movie cards to library
function loadUiLibrary(data) {
    // get div container
    const libraryContainer = document.getElementById("library-container");

    // remove all existing cards
    libraryContainer.innerHTML = '';

    // create new movie cards
    data.forEach( (movie) => {
        const m = createMovieCard(movie);
        libraryContainer.appendChild(m);
    });
}

// get all movies associated with current user from database
async function loadLibraryFromDb() {
    try {
        const res = await fetch(`${BASE_URL}/library`);
        const data = await res.json(); //list of json objects
        return data;
    } 
    catch (error) {
        console.error("Error: " +  error);
    }
}

//@ User Step 4.5: database method
//* movieElement -> movie object to add to database (movie added to the library)
// adds movie to database, called when user clicks on one of the search results
async function sendMovieToBackend(movieElement) {
    // Extract data from data attributes
    const movieData = {
        id: movieElement.dataset.tmdbId,
        original_title: movieElement.dataset.title,
        overview: movieElement.dataset.overview,
        poster_path: movieElement.dataset.posterPath,
        release_date: movieElement.dataset.releaseDate
    }

    try{
        const res = await fetch(`${BASE_URL}/add`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(movieData)
        });
        const text = await res.text();

        if(res.ok) {
            const data = await loadLibraryFromDb();
            console.log(data);
            loadUiLibrary(data);
            closeForm();
        }
    
        if(res.status == 500) {
            console.error(`${res.status}: ${text} , ${res.statusText}`);
            return;
        }
        if(res.status == 400) {
            displayAlreadyExistsAlertInSearchResults(movieElement);
            console.info(`${res.status}: ${text} , ${res.statusText}`);
            return;
        }
    } catch(error) {
        console.error('Error adding movie to the library: ', error);
    }
}

//@ User Step - Description Menu: 5 Star Rating
let selectedRating = 0;
// fill stars when hovering
stars.forEach(star => {
    star.addEventListener('mouseenter', () => {
        fillRatingStars(parseInt(star.dataset.rating));
    });
});

// unfill stars when not hovering
ratingContainer.addEventListener('mouseleave', () => {
    fillRatingStars(selectedRating);
});

// permanent star fill when clicked
stars.forEach(star => {
    star.addEventListener('click', () => {
        const clickedRating = parseInt(star.dataset.rating);
        
        if (selectedRating === clickedRating) {
            selectedRating = 0;  // clear if clicking same star
            star.setAttribute("data-selected", "false");
        } else {
            selectedRating = clickedRating;  // save new rating
            star.setAttribute("data-selected", "true");
        }
        
        fillRatingStars(selectedRating);
    });
});

function fillRatingStars(starNum) {
    stars.forEach(star => {
        const rate = star.dataset.rating;
        if(rate <= starNum) {
            star.classList.add("fa-solid");
            star.classList.remove("fa-regular");
        } else {
            star.classList.remove("fa-solid");
            star.classList.add("fa-regular");
        }
    });
}

const descriptionMenuSaveBtn = document.getElementById("save-btn");
console.log(descriptionMenuSaveBtn);
descriptionMenuSaveBtn.addEventListener('click', () => {
    const tmdbId = descriptionMenu.querySelector('img').dataset.tmdbId;
    const comment = descriptionMenu.querySelector('.comment-container textarea').value;
    console.log("button clicked ", tmdbId, " ", selectedRating,  " ", comment);
    // saveMovieRatingAndComments(tmdbId, selectedRating, comment);
});

// document.addEventListener('click', (e) => {
//     console.log('Clicked element:', e.target);
//     console.log(e.composedPath());
// });

async function saveMovieRatingAndComments(tmdbId, rating, comment) {
    const res = await fetch(`${BASE_URL}/library/${tmdbId}/rating/`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({
            rating: rating,
            comment: comment
        })
    });

    if (!res.ok) {
        alert("Error in saving");
    }
}