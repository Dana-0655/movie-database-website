// Search Functionality with Enhanced API Integration
class SearchManager {
    constructor() {
        this.apiUrl = 'http://localhost:8081/api';
        this.cache = {};
        this.currentQuery = '';
        this.abortController = null;
    }

    // Lightweight suggestion search for fast autocomplete
    async getSuggestions(query) {
        if (!query || query.trim().length < 1) return [];

        const trimmedQuery = query.trim();
        const cacheKey = `suggest_${trimmedQuery.toLowerCase()}`;
        
        if (this.cache[cacheKey]) {
            return this.cache[cacheKey];
        }

        if (this.abortController) {
            this.abortController.abort();
        }
        this.abortController = new AbortController();

        try {
            const response = await fetch(
                `${this.apiUrl}/movies/search/suggestions?query=${encodeURIComponent(trimmedQuery)}`,
                { signal: this.abortController.signal }
            );

            if (!response.ok) return [];

            const results = await response.json();
            
            // Map MongoDB Document (_id) and enriched fields for UI
            const processedResults = results.map(item => {
                return {
                    id: item._id ? (typeof item._id === 'object' ? item._id.$oid : item._id) : item.id,
                    title: item.title,
                    year: item.year,
                    poster: item.poster,
                    plot: item.plot,
                    rating: item.imdb ? item.imdb.rating : item.rating
                };
            });


            this.cache[cacheKey] = processedResults;
            return processedResults;
        } catch (error) {
            if (error.name !== 'AbortError') {
                console.error('Suggestions error:', error);
            }
            return [];
        }
    }

    // Autocomplete search with API
    async autocompleteSearch(query) {
        if (!query || query.trim().length < 1) return [];

        const trimmedQuery = query.trim();
        const cacheKey = `autocomplete_${trimmedQuery.toLowerCase()}`;
        
        if (this.cache[cacheKey]) {
            return this.cache[cacheKey];
        }

        if (this.abortController) {
            this.abortController.abort();
        }
        this.abortController = new AbortController();

        try {
            const response = await fetch(
                `${this.apiUrl}/movies/search/autocomplete?query=${encodeURIComponent(trimmedQuery)}`,
                { signal: this.abortController.signal }
            );

            if (!response.ok) return [];

            const results = await response.json();
            
            // Map and filter for quality data
            const processedResults = results.map(item => {
                return {
                    id: item._id ? (typeof item._id === 'object' ? item._id.$oid : item._id) : item.id,
                    title: item.title,
                    year: item.year,
                    poster: item.poster,
                    plot: item.plot,
                    rating: item.imdb ? item.imdb.rating : item.rating
                };
            });
            
            this.cache[cacheKey] = processedResults;
            return processedResults;
        } catch (error) {
            if (error.name !== 'AbortError') {
                console.error('Autocomplete error:', error);
            }
            return [];
        }
    }

    // Fuzzy search with "Did You Mean?" suggestions
    async fuzzySearch(query) {
        if (!query || query.trim().length < 1) return [];

        const trimmedQuery = query.trim();
        const cacheKey = `fuzzy_${trimmedQuery.toLowerCase()}`;
        
        if (this.cache[cacheKey]) {
            console.log('Using cached fuzzy search results');
            return this.cache[cacheKey];
        }

        try {
            console.log(`Performing fuzzy search for: ${trimmedQuery}`);
            const response = await fetch(
                `${this.apiUrl}/movies/search/fuzzy?query=${encodeURIComponent(trimmedQuery)}`
            );

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            const results = await response.json();
            this.cache[cacheKey] = Array.isArray(results) ? results : [];
            console.log(`Fuzzy search returned ${this.cache[cacheKey].length} results`);
            
            return this.cache[cacheKey];
        } catch (error) {
            console.error('Fuzzy search error:', error);
            // Fallback: use local fuzzy matching
            return this.localFuzzyMatch(trimmedQuery);
        }
    }

    // Local fuzzy matching fallback (when API is unavailable)
    localFuzzyMatch(query) {
        console.log('Using local fuzzy matching fallback');
        // This would be implemented with local movie data
        return [];
    }

    // Get "Did You Mean?" suggestion from backend
    async getSuggestion(query) {
        if (!query || query.trim().length < 3) return null;
        try {
            const response = await fetch(`${this.apiUrl}/movies/search/suggestion?q=${encodeURIComponent(query)}`);
            if (response.status === 204) return null;
            return await response.text();
        } catch (error) {
            console.error('Error fetching suggestion:', error);
            return null;
        }
    }

    // Smart search (searches across actor/director/title/genres)
    async smartSearch(query) {
        if (!query || query.trim().length < 1) return [];

        const trimmedQuery = query.trim();
        const cacheKey = `smart_${trimmedQuery.toLowerCase()}`;
        
        if (this.cache[cacheKey]) {
            console.log('Using cached smart search results');
            return this.cache[cacheKey];
        }

        try {
            console.log(`Performing smart search for: ${trimmedQuery}`);
            const response = await fetch(
                `${this.apiUrl}/movies/search/smart?query=${encodeURIComponent(trimmedQuery)}`
            );

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            const results = await response.json();
            this.cache[cacheKey] = Array.isArray(results) ? results : [];
            console.log(`Smart search returned ${this.cache[cacheKey].length} results`);
            
            return this.cache[cacheKey];
        } catch (error) {
            console.error('Smart search error:', error);
            return [];
        }
    }

    // Search by genre
    async searchByGenre(genre) {
        try {
            const response = await fetch(
                `${this.apiUrl}/movies/search/genre?genre=${encodeURIComponent(genre)}`
            );
            return await response.json();
        } catch (error) {
            console.error('Genre search error:', error);
            return [];
        }
    }

    // Search by year
    async searchByYear(year) {
        try {
            const response = await fetch(
                `${this.apiUrl}/movies/search/year?year=${year}`
            );
            return await response.json();
        } catch (error) {
            console.error('Year search error:', error);
            return [];
        }
    }

    // Search by rating
    async searchByRating(minRating) {
        try {
            const response = await fetch(
                `${this.apiUrl}/movies/search/rating?minRating=${minRating}`
            );
            return await response.json();
        } catch (error) {
            console.error('Rating search error:', error);
            return [];
        }
    }

    // Semantic/vector search (step 7)
    async semanticSearch(query) {
        if (!query || query.trim().length < 1) return [];

        console.log('Performing semantic search...');
        try {
            const response = await fetch(
                `${this.apiUrl}/movies/search/semantic?q=${encodeURIComponent(query)}`
            );
            if (!response.ok) {
                console.warn('Semantic search not available, falling back to smart search');
                return this.smartSearch(query);
            }
            return await response.json();
        } catch (error) {
            console.warn('Semantic search error, using smart search:', error);
            return this.smartSearch(query);
        }
    }

    // Log search query for analytics
    async logSearch(query, searchType, resultsCount, responseTimeMs = 0) {
        try {
            await fetch(`${this.apiUrl}/analytics/logs`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    searchQuery: query,
                    searchType: searchType,
                    resultsCount: resultsCount,
                    responseTimeMs: responseTimeMs,
                    timestamp: new Date().toISOString()
                })
            }).catch(err => console.warn('Analytics logging error:', err));
        } catch (error) {
            console.warn('Error logging search:', error);
        }
    }

    // Clear cache when needed
    clearCache() {
        this.cache = {};
        console.log('Search cache cleared');
    }
}

// Create global search manager instance
const searchManager = new SearchManager();

/**
 * Setup autocomplete for search inputs on any page
 * Supports both homepage (homeSearch) and search page (searchQuery) inputs
 */
function setupSearchAutocomplete() {
    const homeSearch = document.getElementById('homeSearch');
    const searchQuery = document.getElementById('searchQuery');
    const autocompleteDropdown = document.getElementById('autocompleteDropdown');
    const didYouMean = document.getElementById('didYouMean');

    // Setup home search input
    if (homeSearch) {
        setupInputAutocomplete(homeSearch, 'autocompleteDropdown', 'didYouMean');
    }

    // Setup search query input (search.html page)
    if (searchQuery) {
        setupInputAutocomplete(searchQuery, 'autocomplete', 'didYouMean');
    }

    // Close autocomplete when clicking outside
    document.addEventListener('click', (e) => {
        if (autocompleteDropdown && !e.target.closest('.search-container')) {
            autocompleteDropdown.style.display = 'none';
        }
    });
}

/**
 * Setup autocomplete for a specific input element
 */
function setupInputAutocomplete(inputElement, dropdownId, didYouMeanId) {
    let debounceTimer;
    const dropdown = document.getElementById(dropdownId);

    if (!dropdown) return;

    inputElement.addEventListener('input', async (e) => {
        clearTimeout(debounceTimer);
        const query = e.target.value.trim();

        if (query.length < 1) {
            dropdown.style.display = 'none';
            return;
        }

        // Shorter debounce for suggestions (50ms instead of 150ms)
        debounceTimer = setTimeout(async () => {
            try {
                // Use the new lightweight suggestions endpoint
                searchManager.cache = {}; // Force clear cache to ensure fresh results
                let movies = await searchManager.autocompleteSearch(query);
    
                // Quality check: Filter out any movies missing core data (Poster, Plot, Year, Rating)
                // This is a secondary safety layer on top of the backend filters
                movies = movies.filter(m => 
                    m.title && 
                    m.year && 
                    m.poster && 
                    m.poster.length > 5 && // Avoid placeholders
                    m.plot && 
                    m.id
                );
                displayAutocompleteDropdown(movies, query, dropdownId, didYouMeanId);
            } catch (error) {
                console.error('Autocomplete setup error:', error);
            }
        }, 50);
    });

    inputElement.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            performGlobalSearch(inputElement);
        }
    });
}

/**
 * Display autocomplete dropdown with results
 */
function displayAutocompleteDropdown(movies, query, dropdownId, didYouMeanId) {
    const dropdown = document.getElementById(dropdownId);
    const autocompleteList = document.getElementById(dropdownId === 'autocompleteDropdown' ? 'autocompleteList' : 'autocompleteList');
    const didYouMeanEl = document.getElementById(didYouMeanId);

    if (!movies || movies.length === 0) {
        dropdown.style.display = 'none';
        
        // Show "Did You Mean?" suggestion from backend
        if (didYouMeanEl) {
            searchManager.getSuggestion(query).then(suggestion => {
                if (suggestion && suggestion !== query) {
                    showDidYouMeanSuggestion(query, suggestion, didYouMeanId);
                } else {
                    didYouMeanEl.style.display = 'none';
                }
            });
        }
        return;
    }

    // Hide "Did You Mean?" if we have results
    if (didYouMeanEl) {
        didYouMeanEl.style.display = 'none';
    }

    // Display autocomplete items
    const listContainer = autocompleteList || dropdown;
    if (listContainer) {
        listContainer.innerHTML = movies.slice(0, 10).map(movie => `
            <div class="autocomplete-item" onclick="selectFromAutocomplete('${movie.title.replace(/'/g, "\\'")}', '${movie.id}')">
                <div class="suggestion-content">
                    <img src="${movie.poster}" alt="${movie.title}" class="suggestion-poster" onerror="this.src='img/placeholder.png'; this.style.display='none';">
                    <div class="suggestion-info">
                        <span class="suggestion-title">${movie.title}</span>
                        <div class="suggestion-row">
                            <span class="year-badge">${movie.year}</span>
                            ${movie.rating ? `<span class="rating-badge">★ ${movie.rating}</span>` : ''}
                        </div>
                        <p class="suggestion-plot">${movie.plot.substring(0, 60)}...</p>
                    </div>
                </div>
            </div>
        `).join('');
        
        // Add "View All Results" option
        const viewAllDiv = document.createElement('div');
        viewAllDiv.className = 'autocomplete-footer';
        viewAllDiv.innerHTML = `<span>Press Enter for all results for "<strong>${query}</strong>"</span>`;
        viewAllDiv.onclick = () => {
            const inputId = dropdownId === 'autocompleteDropdown' ? 'homeSearch' : 'searchQuery';
            performGlobalSearch(document.getElementById(inputId));
        };
        listContainer.appendChild(viewAllDiv);
    }


    dropdown.style.display = 'block';
}

/**
 * Show "Did You Mean?" suggestion
 */
function showDidYouMeanSuggestion(originalQuery, suggestion, didYouMeanId) {
    const didYouMeanEl = document.getElementById(didYouMeanId);
    if (!didYouMeanEl) return;

    const suggestionEl = didYouMeanEl.querySelector('#suggestedQuery');
    if (suggestionEl) {
        suggestionEl.textContent = suggestion;
        suggestionEl.style.cursor = 'pointer';
        suggestionEl.style.color = '#45B7D1';
        suggestionEl.style.textDecoration = 'underline';
        
        suggestionEl.onclick = () => {
            const inputId = document.getElementById('homeSearch') ? 'homeSearch' : 'searchQuery';
            document.getElementById(inputId).value = suggestion;
            performSearch(document.getElementById(inputId));
        };
    }

    didYouMeanEl.style.display = 'block';
}

/**
 * Select movie from autocomplete dropdown
 */
function selectFromAutocomplete(title, id) {
    // Hide dropdowns
    document.querySelectorAll('[id$="Dropdown"]').forEach(el => el.style.display = 'none');
    
    // Save ID to sessionStorage so movie.html can load it even if URL param is stripped
    sessionStorage.setItem('pendingMovieId', id);
    window.location.href = `movie.html?id=${id}`;
}

/**
 * Perform search based on input from global context (e.g. index.html)
 */
async function performGlobalSearch(inputElement) {
    const query = inputElement.value.trim();
    
    if (!query) {
        alert('Please enter a search query');
        return;
    }

    console.log(`Performing search for: ${query}`);

    const startTime = performance.now();
    const results = await searchManager.smartSearch(query);
    const searchType = 'search'; 

    const responseTime = Math.round(performance.now() - startTime);
    
    // Log the search for analytics
    searchManager.logSearch(query, searchType, results.length, responseTime);

    // If results are empty, try to get a suggestion
    if (results.length === 0) {
        const suggestion = await searchManager.getSuggestion(query);
        if (suggestion) {
            showDidYouMeanSuggestion(query, suggestion, 'didYouMean');
        }
    } else {
        // Hide "Did You Mean?" if we have results
        const didYouMeanEl = document.getElementById('didYouMean');
        if (didYouMeanEl) didYouMeanEl.style.display = 'none';
    }

    // If on search page, display results
    const searchResults = document.getElementById('searchResults');
    if (searchResults) {
        displaySearchResults(results, query);
    } else {
        window.location.href = `search.html?q=${encodeURIComponent(query)}`;    }
}

/**
 * Display search results
 */
function displaySearchResults(movies, query) {
    const container = document.getElementById('searchResults');
    const countDiv = document.getElementById('resultCount');

    if (!container) return;

    if (countDiv) {
        countDiv.textContent = `Found ${movies.length} result(s) for "${query}"`;
    }

    if (!movies || movies.length === 0) {
        container.innerHTML = `
            <div class="no-results" style="grid-column: 1 / -1; text-align: center; padding: 4rem 2rem; color: #999; display: flex; flex-direction: column; align-items: center; justify-content: center;">
                <div style="font-size: 5rem; margin-bottom: 1.5rem; opacity: 0.8;">🎬</div>
                <h2 style="color: #FF6B6B; font-size: 1.8rem; margin: 0; font-weight: 800;">the movie currently not available</h2>
                <p style="margin-top: 1rem; font-size: 1.1rem;">Try a different search or browse popular genres above.</p>
            </div>
        `;
        return;
    }

    container.innerHTML = movies.map((movie, index) => `
        <div class="movie-card" style="animation-delay: ${index * 0.05}s;" onclick="goToMovieDetail('${movie.id}')">
            <div class="movie-info">
                <h3>${highlightQuery(movie.title, query)}</h3>
                <p class="year-rating">
                    ${movie.year || 'N/A'}
                </p>
            </div>
        </div>
    `).join('');
}

/**
 * Highlight matching query text in results
 */
function highlightQuery(text, query) {
    if (!query) return text;
    const regex = new RegExp(`(${query})`, 'gi');
    return text.replace(regex, '<mark style="background: rgba(69, 183, 209, 0.3);">$1</mark>');
}

/**
 * Navigate to movie detail page
 */
function goToMovieDetail(id) {
    sessionStorage.setItem('pendingMovieId', id);
    window.location.href = `movie.html?id=${id}`;
}

/**
 * Clear search input and hide clear button
 * Defined globally for onclick access
 */
window.clearSearch = function(inputId) {
    console.log('🧹 Clearing search input:', inputId);
    const input = document.getElementById(inputId);
    if (!input) return;
    
    input.value = '';
    input.focus();
    
    // Hide the clear button
    const clearBtnId = inputId === 'homeSearch' ? 'clearHome' : 'clearSearch';
    const clearBtn = document.getElementById(clearBtnId);
    if (clearBtn) clearBtn.style.display = 'none';
    
    // Hide autocomplete if active
    const autocompleteDropdown = document.getElementById('autocompleteDropdown');
    const autocompleteList = document.getElementById('autocomplete');
    if (autocompleteDropdown) autocompleteDropdown.style.display = 'none';
    if (autocompleteList) autocompleteList.style.display = 'none';
};

// Also define as local for transition/backwards compat if needed
const clearSearch = window.clearSearch;

// Function to refresh button visibility based on current input value
function refreshClearButtonVisibility() {
    const searchInputs = [
        { id: 'homeSearch', btn: 'clearHome' },
        { id: 'searchQuery', btn: 'clearSearch' }
    ];
    
    searchInputs.forEach(item => {
        const input = document.getElementById(item.id);
        const btn = document.getElementById(item.btn);
        
        if (input && btn) {
            btn.style.display = input.value.trim().length > 0 ? 'flex' : 'none';
        }
    });
}

// Initialize clear button visibility listeners
document.addEventListener('DOMContentLoaded', () => {
    const searchInputs = [
        { id: 'homeSearch', btn: 'clearHome' },
        { id: 'searchQuery', btn: 'clearSearch' }
    ];
    
    searchInputs.forEach(item => {
        const input = document.getElementById(item.id);
        const btn = document.getElementById(item.btn);
        
        if (input && btn) {
            input.addEventListener('input', refreshClearButtonVisibility);
        }
    });
    
// Trigger initial check
    refreshClearButtonVisibility();
});

// Extra check for window.onload because search.html populates text in window.onload
// We use a multi-stage check to handle slow-loading scripts or API delays
window.addEventListener('load', () => {
    refreshClearButtonVisibility();
    
    // Check again after short delays to catch scripts that run in onload
    setTimeout(refreshClearButtonVisibility, 100);
    setTimeout(refreshClearButtonVisibility, 500);
    setTimeout(refreshClearButtonVisibility, 1000);
    
    // Final defensive check after 2 seconds
    setTimeout(refreshClearButtonVisibility, 2000);
});
