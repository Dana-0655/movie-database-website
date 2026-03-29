// Voice Search API Implementation
class VoiceSearchManager {
    constructor() {
        // Check browser support
        const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition || window.mozSpeechRecognition || window.msSpeechRecognition;
        
        this.recognition = null;
        this.isListening = false;
        this.currentCallback = null;
        this.lastInterimTranscript = ''; // fallback if final result never fires

        if (!SpeechRecognition) {
            console.warn('Speech Recognition not supported in this browser');
            this.supported = false;
            return;
        }

        this.supported = true;
        this.recognition = new SpeechRecognition();
        this.setupRecognition();
        
        console.log('Voice Search initialized successfully');
    }

    setupRecognition() {
        if (!this.recognition) return;

        this.recognition.continuous = false;
        this.recognition.interimResults = true;
        this.recognition.language = navigator.language || 'en-US';

        this.recognition.onstart = () => {
            this.isListening = true;
            console.log('🎤 Voice recognition started');
            this.updateVoiceButtonUI(true);
            
            // Give visual feedback in input placeholder
            const homeSearch = document.getElementById('homeSearch');
            const searchQuery = document.getElementById('searchQuery');
            if (homeSearch) { this.originalHomePlaceholder = homeSearch.placeholder; homeSearch.placeholder = "Listening... Speak now"; homeSearch.value = ""; }
            if (searchQuery) { this.originalSearchPlaceholder = searchQuery.placeholder; searchQuery.placeholder = "Listening... Speak now"; searchQuery.value = ""; }
        };

        this.recognition.onend = () => {
            this.isListening = false;
            console.log('🎤 Voice recognition ended');
            this.updateVoiceButtonUI(false);
            
            // Reset visual feedback in input placeholder
            const homeSearch = document.getElementById('homeSearch');
            const searchQuery = document.getElementById('searchQuery');
            if (homeSearch && this.originalHomePlaceholder) homeSearch.placeholder = this.originalHomePlaceholder;
            if (searchQuery && this.originalSearchPlaceholder) searchQuery.placeholder = this.originalSearchPlaceholder;

            // Fallback: if we captured interim text but never got a final result, use it now
            if (this.lastInterimTranscript && this.currentCallback) {
                console.log('Using interim transcript as fallback:', this.lastInterimTranscript);
                this.processFinalTranscript(this.lastInterimTranscript.trim());
                this.lastInterimTranscript = '';
            }
        };

        this.recognition.onerror = (event) => {
            console.error('Speech recognition error:', event.error);
            this.handleVoiceError(event.error);
        };

        this.recognition.onresult = (event) => {
            let interimTranscript = '';
            let finalTranscript = '';

            for (let i = event.resultIndex; i < event.results.length; i++) {
                const transcript = event.results[i][0].transcript;

                if (event.results[i].isFinal) {
                    finalTranscript += transcript + ' ';
                } else {
                    interimTranscript += transcript;
                }
            }

            // Show interim results directly in the search box
            if (interimTranscript) {
                console.log('Interim:', interimTranscript);
                this.lastInterimTranscript = interimTranscript; // save for onend fallback
                
                // Update the actual search input field
                const homeSearch = document.getElementById('homeSearch');
                const searchQuery = document.getElementById('searchQuery');
                if (homeSearch) homeSearch.value = interimTranscript;
                if (searchQuery) searchQuery.value = interimTranscript;
                
                // Keep button showing mic icon
                const voiceBtn = document.querySelector('.voice-btn');
                if (voiceBtn) voiceBtn.textContent = '🎤';
            }

            // Process final results
            if (finalTranscript.trim()) {
                console.log('Final transcript:', finalTranscript);
                this.lastInterimTranscript = ''; // clear fallback, final result is available
                this.processFinalTranscript(finalTranscript.trim());
            }
        };
    }

    startListening(callback) {
        if (!this.supported) {
            alert('Voice search is not supported in your browser');
            return;
        }

        if (this.isListening) {
            console.warn('Already listening');
            return;
        }

        this.currentCallback = callback;
        console.log('Starting voice recognition...');

        // Request microphone explicitly via WebRTC to ensure hardware is bound
        if (navigator.mediaDevices && navigator.mediaDevices.getUserMedia) {
            navigator.mediaDevices.getUserMedia({ audio: true })
                .then(stream => {
                    // Close the WebRTC stream, we just needed to wake the permissions/hardware
                    stream.getTracks().forEach(track => track.stop());
                    
                    try {
                        this.recognition.start();
                    } catch (error) {
                        console.error('Error starting recognition after getUserMedia:', error);
                        this.handleVoiceError('aborted');
                    }
                })
                .catch(err => {
                    console.error('Media devices error:', err);
                    this.handleVoiceError('not-allowed');
                });
        } else {
            try {
                this.recognition.start();
            } catch (error) {
                console.error('Error starting recognition:', error);
            }
        }
    }

    stopListening() {
        if (this.recognition && this.isListening) {
            console.log('Stopping voice recognition');
            this.recognition.stop();
        }
    }

    processFinalTranscript(transcript) {
        console.log('Processing transcript:', transcript);

        if (this.currentCallback) {
            this.currentCallback(transcript);
            this.currentCallback = null;
        }

        this.stopListening();
    }

    handleVoiceError(error) {
        const errorMessages = {
            'no-speech': 'No speech detected. Please try again.',
            'audio-capture': 'No microphone detected. Please check permissions.',
            'network': 'Network error. Please try again.',
            'not-allowed': 'Microphone access denied. Please enable in browser settings.',
            'aborted': 'Voice recognition cancelled.',
            'service-not-allowed': 'Speech recognition service not available.'
        };

        const message = errorMessages[error] || error;
        console.error(`Voice error: ${message}`);
        this.updateVoiceButtonText(`Error: ${message}`);
        
        // Show error clearly in the search box
        const homeSearch = document.getElementById('homeSearch');
        const searchQuery = document.getElementById('searchQuery');
        if (homeSearch) { homeSearch.value = ""; homeSearch.placeholder = `❌ ${message}`; }
        if (searchQuery) { searchQuery.value = ""; searchQuery.placeholder = `❌ ${message}`; }

        // Reset after 3 seconds
        setTimeout(() => {
            this.updateVoiceButtonUI(false);
            if (homeSearch && this.originalHomePlaceholder) homeSearch.placeholder = this.originalHomePlaceholder;
            if (searchQuery && this.originalSearchPlaceholder) searchQuery.placeholder = this.originalSearchPlaceholder;
        }, 4000);
    }

    updateVoiceButtonUI(isListening) {
        const voiceBtn = document.querySelector('.voice-btn');
        if (!voiceBtn) return;

        if (isListening) {
            voiceBtn.classList.add('listening');
            voiceBtn.style.animation = 'pulse 1s infinite';
        } else {
            voiceBtn.classList.remove('listening');
            voiceBtn.style.animation = 'none';
            voiceBtn.textContent = '🎤';
        }
    }

    updateVoiceButtonText(text) {
        const voiceBtn = document.querySelector('.voice-btn');
        if (voiceBtn && text.length < 30) {
            voiceBtn.textContent = text;
        }
    }

    isSupported() {
        return this.supported;
    }
}

// Create global voice manager instance
const voiceManager = new VoiceSearchManager();

/**
 * Global function to start voice search
 */
function startListening(callback) {
    if (!voiceManager.isSupported()) {
        alert('Voice search is not supported in your browser');
        return;
    }

    console.log('Starting voice search...');
    voiceManager.startListening((transcript) => {
        console.log('Voice result:', transcript);
        
        if (callback) {
            callback(transcript);
        } else {
            // Default: search on the current page
            const homeSearch = document.getElementById('homeSearch');
            const searchQuery = document.getElementById('searchQuery');
            
            if (homeSearch) {
                homeSearch.value = transcript;
                performSearch(homeSearch);
            } else if (searchQuery) {
                searchQuery.value = transcript;
                performSearch(searchQuery);
            }
        }
    });
}

/**
 * Global function to stop voice search
 */
function stopListening() {
    voiceManager.stopListening();
}

/**
 * Setup voice button - no-op since onclick handlers in HTML manage voice triggering.
 * Previously this added a duplicate click listener causing InvalidStateError.
 */
function setupVoiceButton() {
    const voiceBtn = document.querySelector('.voice-btn');
    if (!voiceBtn) return;
    console.log('Voice button ready (onclick handled by page)');
}

// Initialize voice button on page load
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', setupVoiceButton);
} else {
    setupVoiceButton();
}
