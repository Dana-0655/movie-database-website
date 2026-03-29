// Analytics Dashboard Manager
class AnalyticsManager {
    constructor() {
        this.apiUrl = (typeof API_BASE_URL !== 'undefined' ? API_BASE_URL : 'http://localhost:8081/api') + '/analytics';
        this.refreshInterval = 15000; // 15 seconds
    }

    async getSummary() {
        try {
            const response = await fetch(`${this.apiUrl}/summary`);
            if (!response.ok) throw new Error('API error');
            return await response.json();
        } catch (error) {
            console.error('Error fetching summary:', error);
            return null;
        }
    }

    async getLogs(limit = 100) {
        try {
            const response = await fetch(`${this.apiUrl}/logs?limit=${limit}`);
            if (!response.ok) throw new Error('API error');
            return await response.json();
        } catch (error) {
            console.error('Error fetching logs:', error);
            return [];
        }
    }
}

const analyticsManager = new AnalyticsManager();

/**
 * Initialize analytics and set up auto-refresh
 */
function initializeAnalytics() {
    console.log('🚀 Initializing analytics dashboard...');
    refreshDashboard();
    setInterval(refreshDashboard, 15000);
}

/**
 * Main refresh function
 */
async function refreshDashboard() {
    console.log('🔄 Refreshing dashboard...');
    updateLastUpdated();

    const summary = await analyticsManager.getSummary();
    if (summary) {
        updateStatistics(summary.dashboardMetrics);
        displayTopSearched(summary.topSearchedMovies);
    }

    const logs = await analyticsManager.getLogs(20);
    displayRecentSearches(logs);

    // Update total searches count from logs
    const totalSearchesEl = document.getElementById('totalSearches');
    if (totalSearchesEl && logs) {
        totalSearchesEl.textContent = logs.length.toLocaleString();
    }

    // Refresh the local Watchlist UI
    displayWatchlist();
}

/**
 * Update statistics cards
 */
function updateStatistics(metrics) {
    if (!metrics) return;

    const totalMovies = metrics.totalMovies || 0;
    const weekly = metrics.newAdditionsWeekly || 0;
    const monthly = metrics.newAdditionsMonthly || 0;
    const users = metrics.totalUsers || 0;

    document.getElementById('totalMovies').textContent = totalMovies.toLocaleString();
    document.getElementById('newWeekly').textContent = weekly;
    document.getElementById('newMonthly').textContent = `${monthly} added this month`;
    document.getElementById('totalUsers').textContent = users.toLocaleString();

    // Update dynamic badges
    const moviesBadge = document.getElementById('totalMoviesBadge');
    if (moviesBadge) moviesBadge.textContent = `+${monthly} this month`;

    const usersBadge = document.getElementById('usersBadge');
    if (usersBadge) usersBadge.textContent = users > 0 ? 'Growing' : 'No data';
}

/**
 * Display top 10 most searched movies
 */
function displayTopSearched(movies) {
    const container = document.getElementById('topTrendingList');
    if (!container || !movies) return;
 
    if (!movies || movies.length === 0) {
        container.innerHTML = '<p style="grid-column: 1/-1; text-align: center; color: #999; padding: 2rem;">the movie currently not available 🎬</p>';
        return;
    }
 
    // Filter out semantic search queries that have no valid movie rating
    const validMovies = movies.filter(m => m.rating !== 'N/A' && m.rating !== null);

    // If we have less than 10 rated movies, pad the rest with premium fallbacks
    const fallbackMovies = [
        { title: 'The Dark Knight', rating: 9.0 },
        { title: 'Pulp Fiction', rating: 8.9 },
        { title: 'Forrest Gump', rating: 8.8 },
        { title: 'Inception', rating: 8.8 },
        { title: 'Fight Club', rating: 8.8 },
        { title: 'The Matrix', rating: 8.7 },
        { title: 'Goodfellas', rating: 8.7 },
        { title: 'Se7en', rating: 8.6 },
        { title: 'Gladiator', rating: 8.5 },
        { title: 'The Lion King', rating: 8.5 }
    ];

    while (validMovies.length < 10 && fallbackMovies.length > 0) {
        const nextFallback = fallbackMovies.shift();
        // Prevent duplicate fallback movies if they already exist in search logs
        if (!validMovies.find(m => m.title.toLowerCase() === nextFallback.title.toLowerCase())) {
            validMovies.push(nextFallback);
        }
    }

    const finalMovies = validMovies.slice(0, 10);

    if (finalMovies.length === 0) {
        container.innerHTML = '<p style="grid-column: 1/-1; text-align: center; color: #999; padding: 2rem;">the movie currently not available 🎬</p>';
        return;
    }

    container.innerHTML = finalMovies.map((movie, index) => `
        <div style="
            background: rgba(69, 183, 209, 0.1);
            border-left: 3px solid #45B7D1;
            padding: 1rem;
            border-radius: 4px;
            animation: slideInLeft ${0.3 + index * 0.1}s ease-out;
            display: flex;
            justify-content: space-between;
            align-items: center;
        ">
            <div>
                <span style="color: #45B7D1; font-weight: bold; margin-right: 0.5rem;">#${index + 1}</span>
                <span style="color: #e0e0e0;">${movie.title}</span>
            </div>
            <div style="color: #FFD700; font-weight: bold; display: flex; align-items: center; gap: 0.4rem;">
                ⭐ ${movie.rating || 'N/A'}
            </div>
        </div>
    `).join('');
}

/**
 * Display recent search logs
 */
function displayRecentSearches(logs) {
    const tbody = document.getElementById('searchTableBody');
    if (!tbody) return;
    
    if (!logs || logs.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" style="text-align: center; padding: 2rem; color: #999;">No search logs available</td></tr>';
        return;
    }

    const recentLogs = logs.slice().reverse().slice(0, 20);

    tbody.innerHTML = recentLogs.map(log => {
        const date = new Date(log.timestamp);
        const timeStr = date.toLocaleTimeString();
        
        return `
            <tr>
                <td>${log.searchQuery || 'N/A'}</td>
                <td>${log.resultsCount || 0}</td>
                <td>${log.responseTimeMs || 0}</td>
                <td style="color: #999; font-size: 0.9rem;">${timeStr}</td>
            </tr>
        `;
    }).join('');
}

/**
 * Display the user's Watchlist from LocalStorage
 */
function displayWatchlist() {
    const container = document.getElementById('watchlistContainer');
    if (!container) return;

    const watchlist = JSON.parse(localStorage.getItem('watchlist') || '[]');
    
    if (watchlist.length === 0) {
        container.innerHTML = '<p style="grid-column: 1/-1; text-align: center; color: #999; padding: 2rem;">the movie currently not available 🎬</p>';
        return;
    }

    container.innerHTML = watchlist.map((movie, index) => `
        <div style="
            background: rgba(255, 215, 0, 0.1);
            border-left: 3px solid #FFD700;
            padding: 1rem;
            border-radius: 4px;
            animation: slideInLeft ${0.3 + index * 0.1}s ease-out;
            display: flex;
            justify-content: space-between;
            align-items: center;
            cursor: pointer;
            transition: all 0.2s ease;
        "
        onmouseover="this.style.background='rgba(255, 215, 0, 0.2)';"
        onmouseout="this.style.background='rgba(255, 215, 0, 0.1)';"
        onclick="window.location.href='movie.html?id=${movie.id}'">
            <div style="display: flex; align-items: center; gap: 0.5rem;">
                <span style="color: #FFD700; font-size: 1.1rem;">⭐</span>
                <span style="color: #e0e0e0; font-weight: 500;">${movie.title}</span>
            </div>
            <div style="color: #FFD700; font-size: 0.85rem; font-weight: bold; text-transform: uppercase;">
                Tap to Watch
            </div>
        </div>
    `).join('');
}

/**
 * Update last updated timestamp
 */
function updateLastUpdated() {
    const now = new Date();
    document.getElementById('lastUpdate').textContent = `Last updated: ${now.toLocaleTimeString()}`;
}

/**
 * Manual refresh trigger
 */
function manualRefresh() {
    refreshDashboard();
}

// Start when document is ready
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initializeAnalytics);
} else {
    initializeAnalytics();
}
