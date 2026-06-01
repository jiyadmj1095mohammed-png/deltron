/**
 * AURA-HABIT RPG Behavioral Modification System Engine
 * Platform: Android Web High-Fidelity Simulation
 * Cycle: 90-Day Tactical Routine Implementation
 */

// Initialize Audio Context (Lazy-loaded upon first interaction)
let audioCtx = null;

function initAudio() {
  if (!audioCtx) {
    audioCtx = new (window.AudioContext || window.webkitAudioContext)();
  }
}

// SYNTHESIZER ENGINE (Web Audio API)
const Synth = {
  playGlitch: () => {
    initAudio();
    if (!audioCtx) return;
    const osc = audioCtx.createOscillator();
    const filter = audioCtx.createBiquadFilter();
    const gain = audioCtx.createGain();

    osc.type = 'sawtooth';
    osc.frequency.setValueAtTime(80, audioCtx.currentTime);
    osc.frequency.exponentialRampToValueAtTime(800, audioCtx.currentTime + 0.15);
    osc.frequency.linearRampToValueAtTime(50, audioCtx.currentTime + 0.3);

    filter.type = 'bandpass';
    filter.frequency.setValueAtTime(300, audioCtx.currentTime);
    filter.frequency.exponentialRampToValueAtTime(3000, audioCtx.currentTime + 0.15);
    filter.Q.setValueAtTime(10, audioCtx.currentTime);

    gain.gain.setValueAtTime(0.3, audioCtx.currentTime);
    gain.gain.linearRampToValueAtTime(0.01, audioCtx.currentTime + 0.3);

    osc.connect(filter);
    filter.connect(gain);
    gain.connect(audioCtx.destination);

    osc.start();
    osc.stop(audioCtx.currentTime + 0.3);
  },

  playTap: () => {
    initAudio();
    if (!audioCtx) return;
    const osc = audioCtx.createOscillator();
    const gain = audioCtx.createGain();

    osc.type = 'sine';
    osc.frequency.setValueAtTime(1200, audioCtx.currentTime);
    osc.frequency.exponentialRampToValueAtTime(150, audioCtx.currentTime + 0.05);

    gain.gain.setValueAtTime(0.08, audioCtx.currentTime);
    gain.gain.linearRampToValueAtTime(0.001, audioCtx.currentTime + 0.05);

    osc.connect(gain);
    gain.connect(audioCtx.destination);

    osc.start();
    osc.stop(audioCtx.currentTime + 0.05);
  },

  playSuccess: () => {
    initAudio();
    if (!audioCtx) return;
    const now = audioCtx.currentTime;
    
    // Play an elegant pentatonic arpeggio (C major vibe)
    const notes = [523.25, 659.25, 783.99, 1046.50]; // C5, E5, G5, C6
    notes.forEach((freq, idx) => {
      const osc = audioCtx.createOscillator();
      const gain = audioCtx.createGain();
      
      osc.type = 'triangle';
      osc.frequency.setValueAtTime(freq, now + idx * 0.07);
      
      gain.gain.setValueAtTime(0.12, now + idx * 0.07);
      gain.gain.linearRampToValueAtTime(0.001, now + idx * 0.07 + 0.25);
      
      osc.connect(gain);
      gain.connect(audioCtx.destination);
      
      osc.start(now + idx * 0.07);
      osc.stop(now + idx * 0.07 + 0.25);
    });
  },

  playFail: () => {
    initAudio();
    if (!audioCtx) return;
    const osc = audioCtx.createOscillator();
    const filter = audioCtx.createBiquadFilter();
    const gain = audioCtx.createGain();

    osc.type = 'sawtooth';
    osc.frequency.setValueAtTime(120, audioCtx.currentTime);
    osc.frequency.linearRampToValueAtTime(45, audioCtx.currentTime + 0.35);

    filter.type = 'lowpass';
    filter.frequency.setValueAtTime(350, audioCtx.currentTime);

    gain.gain.setValueAtTime(0.25, audioCtx.currentTime);
    gain.gain.linearRampToValueAtTime(0.001, audioCtx.currentTime + 0.35);

    osc.connect(filter);
    filter.connect(gain);
    gain.connect(audioCtx.destination);

    osc.start();
    osc.stop(audioCtx.currentTime + 0.35);
  },

  playTick: () => {
    initAudio();
    if (!audioCtx) return;
    const osc = audioCtx.createOscillator();
    const gain = audioCtx.createGain();

    osc.type = 'sine';
    osc.frequency.setValueAtTime(800, audioCtx.currentTime);

    gain.gain.setValueAtTime(0.03, audioCtx.currentTime);
    gain.gain.linearRampToValueAtTime(0.001, audioCtx.currentTime + 0.02);

    osc.connect(gain);
    gain.connect(audioCtx.destination);

    osc.start();
    osc.stop(audioCtx.currentTime + 0.02);
  }
};

// RPG CONSTANTS & DEFAULT REPLACEMENT RECOMMENDATIONS
const RECOMMENDED_REPLACEMENTS = [
  {
    id: 'ai-smoke-swap',
    name: 'Ice Hydration routine',
    desc: 'Replace physical vapes and nicotine cues with a 250ml intake of ice-cold mineral water. Triggers double-tap positive validation.',
    type: 'binary',
    category: 'good',
    targetHabitId: 'Smoking',
    points: 15,
    xpReward: { Discipline: 5, Wisdom: 3 }
  },
  {
    id: 'ai-alcohol-swap',
    name: 'Guided Mind Breathing',
    desc: 'Counteract social alcohol dependencies with a 5-minute deep focus box breathing protocol (4-4-4-4). Complete on double-tap.',
    type: 'binary',
    category: 'good',
    targetHabitId: 'Alcohol',
    points: 15,
    xpReward: { Focus: 6, Discipline: 4 }
  },
  {
    id: 'ai-games-swap',
    name: 'Strength Calisthenics',
    desc: 'Whenever experiencing low dopamine triggers or gaming relapses, replace with a set of 20 quick tempo bodyweight squats.',
    type: 'binary',
    category: 'good',
    targetHabitId: 'VideoGames',
    points: 10,
    xpReward: { Strength: 8, Focus: 2 }
  },
  {
    id: 'ai-junk-swap',
    name: 'Nuts Energy Intake',
    desc: 'Eradicate processed sugar cravings. Substitute fast foods with a portion-controlled handful of raw almonds and walnuts.',
    type: 'binary',
    category: 'good',
    targetHabitId: 'JunkFood',
    points: 12,
    xpReward: { Wisdom: 4, Strength: 4 }
  }
];

// STATE MANAGEMENT
let state = {
  firstProvision: true,
  userProfile: {
    name: 'Aura Seeker',
    age: '18-24',
    gender: 'Male',
    qol: 'lowest',
    focusQuadrants: ['Discipline', 'Mental'],
    frictionPoints: ['Procrastination', 'LowEnergy'],
    addictions: ['Smoking'],
    challengeThreshold: 'steady',
    antiIdentity: '',
    vowSignature: [],
    storageMode: 'local', // 'local' or 'cloud'
    email: 'aura.seeker@firebase.net'
  },
  currency: {
    points: 120,
    gems: 15,
    streakTokens: 2
  },
  attributes: {
    Wisdom: 40,
    Confidence: 35,
    Strength: 30,
    Discipline: 50,
    Focus: 45
  },
  fundamentals: {
    water: { value: 2.5, target: 3.5, unit: 'L' },
    sleep: { value: 7.2, target: 8.0, unit: 'h' },
    calories: { value: 1850, target: 2400, unit: 'kcal' }
  },
  habits: [
    {
      id: 'Smoking',
      name: 'Smoke-Free Tracker',
      desc: 'Eradicate physical tobacco vaping habits.',
      type: 'binary',
      category: 'bad',
      streak: 5,
      history: Array(90).fill('good-done'), // Default matrix entries
      currentProgress: 0,
      xpPenalty: { Discipline: 3, Focus: 2 },
      pointsPenalty: 15
    },
    {
      id: 'Hydration',
      name: 'Hydration Target slider',
      desc: 'Maintains biological hydration metrics. Press and hold to level volume.',
      type: 'metric',
      category: 'good',
      streak: 12,
      history: Array(90).fill('good-done'),
      currentProgress: 2.5, // Current liters
      targetLimit: 3.5,
      unit: 'L',
      xpReward: { Discipline: 2, Focus: 2 }
    }
  ],
  claimedMilestone: false
};

// Database persistence layers
const DB = {
  save: () => {
    localStorage.setItem('AURA_HABIT_STATE', JSON.stringify(state));
  },
  load: () => {
    const data = localStorage.getItem('AURA_HABIT_STATE');
    if (data) {
      state = JSON.parse(data);
    }
  },
  reset: () => {
    localStorage.removeItem('AURA_HABIT_STATE');
  }
};

// MAIN INITIALIZER
window.addEventListener('DOMContentLoaded', () => {
  DB.load();
  setupEventListeners();
  triggerSplashSequence();
});

// CINEMATIC SPLASH & AUTHENTICATION SEQUENCE
function triggerSplashSequence() {
  const splash = document.getElementById('splash-screen');
  const auth = document.getElementById('auth-portal');
  const wizard = document.getElementById('onboarding-wizard');
  const appLayout = document.getElementById('app-layout');

  // Fade-in is handled by CSS, wait 1500ms for full opacity
  setTimeout(() => {
    // Trigger electronic glitch sound
    Synth.playGlitch();
    
    // Add glitch classes to logo and title
    splash.classList.add('glitch-active');
    
    // Play glitch sequence for 300ms, then remove
    setTimeout(() => {
      splash.classList.remove('glitch-active');
      
      // Start splash screen fade out (lasts 450ms)
      splash.style.opacity = '0';
      
      setTimeout(() => {
        splash.classList.add('hidden');
        
        // Check route
        if (state.firstProvision) {
          auth.classList.remove('hidden');
          setTimeout(() => {
            document.getElementById('auth-card').classList.add('show');
          }, 50);
        } else {
          appLayout.classList.remove('hidden');
          initApplicationViews();
        }
      }, 450);
    }, 300);
  }, 1500);
}

// ONBOARDING SIGNATURE PAD (CANVAS)
let isDrawing = false;
let sigCanvas = null;
let sigCtx = null;
let signatureCoordinates = [];

function initSignaturePad() {
  sigCanvas = document.getElementById('signature-pad');
  sigCtx = sigCanvas.getContext('2d');
  
  // Resize canvas to match css container
  sigCanvas.width = sigCanvas.offsetWidth;
  sigCanvas.height = sigCanvas.offsetHeight;
  
  sigCtx.strokeStyle = 'var(--neon-blue)';
  sigCtx.lineWidth = 3;
  sigCtx.lineCap = 'round';
  sigCtx.lineJoin = 'round';

  const getPos = (e) => {
    const rect = sigCanvas.getBoundingClientRect();
    const clientX = e.clientX !== undefined ? e.clientX : (e.touches && e.touches[0] ? e.touches[0].clientX : 0);
    const clientY = e.clientY !== undefined ? e.clientY : (e.touches && e.touches[0] ? e.touches[0].clientY : 0);
    return {
      x: clientX - rect.left,
      y: clientY - rect.top
    };
  };

  const startDraw = (e) => {
    isDrawing = true;
    const pos = getPos(e);
    sigCtx.beginPath();
    sigCtx.moveTo(pos.x, pos.y);
    signatureCoordinates.push(pos);
    Synth.playTick();
  };

  const draw = (e) => {
    if (!isDrawing) return;
    e.preventDefault();
    const pos = getPos(e);
    sigCtx.lineTo(pos.x, pos.y);
    sigCtx.stroke();
    signatureCoordinates.push(pos);
    
    // Play a tick sound every 10 coordinate updates
    if (signatureCoordinates.length % 10 === 0) {
      Synth.playTick();
    }

    // Dynamic Visual Feedback (Green success text)
    if (signatureCoordinates.length >= 3) {
      const label = document.querySelector('.vow-vow-details');
      if (label) {
        label.textContent = '✓ Vow Signature Validated & Secured';
        label.style.color = 'var(--emerald-success)';
        label.style.borderColor = 'rgba(0, 230, 118, 0.3)';
        label.style.background = 'rgba(0, 230, 118, 0.03)';
      }
    }
  };

  const stopDraw = () => {
    isDrawing = false;
  };

  // Mouse Listeners
  sigCanvas.addEventListener('mousedown', startDraw);
  sigCanvas.addEventListener('mousemove', draw);
  sigCanvas.addEventListener('mouseup', stopDraw);
  sigCanvas.addEventListener('mouseleave', stopDraw);

  // Touch Listeners (Mobile compatibility)
  sigCanvas.addEventListener('touchstart', startDraw);
  sigCanvas.addEventListener('touchmove', draw);
  sigCanvas.addEventListener('touchend', stopDraw);

  // Clear button listener
  document.getElementById('clear-signature-btn').addEventListener('click', (e) => {
    e.preventDefault();
    sigCtx.clearRect(0, 0, sigCanvas.width, sigCanvas.height);
    signatureCoordinates = [];
    Synth.playTap();
    
    const label = document.querySelector('.vow-vow-details');
    if (label) {
      label.textContent = 'Draw signature in the box to enable dashboard progression';
      label.style.color = 'var(--cyber-amethyst)';
      label.style.borderColor = 'var(--bg-card-border)';
      label.style.background = 'rgba(189, 0, 255, 0.02)';
    }
  });
}

// WIZARD NAVIGATION & CALCULATIONS
let onboardStep = 1;
const totalOnboardSteps = 4;

function setupEventListeners() {
  // Login trigger
  document.getElementById('google-login-btn').addEventListener('click', () => {
    Synth.playSuccess();
    document.getElementById('auth-portal').classList.add('hidden');
    document.getElementById('onboarding-wizard').classList.remove('hidden');
    initSignaturePad();
    updateOnboardingStep();
  });

  // Step Select-cards click delegation
  const addOptionListeners = (containerId) => {
    const container = document.getElementById(containerId);
    if (!container) return;
    container.addEventListener('click', (e) => {
      const card = e.target.closest('.select-card');
      if (!card) return;
      container.querySelectorAll('.select-card').forEach(el => el.classList.remove('selected'));
      card.classList.add('selected');
      Synth.playTap();
    });
  };

  addOptionListeners('age-options');
  addOptionListeners('gender-options');
  addOptionListeners('qol-options');
  addOptionListeners('challenge-options');

  // Step Multi-cards click delegation
  const addMultiListeners = (containerId) => {
    const container = document.getElementById(containerId);
    if (!container) return;
    container.addEventListener('click', (e) => {
      const card = e.target.closest('.multi-card');
      if (!card) return;
      card.classList.toggle('selected');
      Synth.playTap();
    });
  };

  addMultiListeners('focus-options');
  addMultiListeners('friction-options');
  addMultiListeners('addiction-options');

  // Wizard Nav Actions
  const prevBtn = document.getElementById('onboard-prev-btn');
  const nextBtn = document.getElementById('onboard-next-btn');

  nextBtn.addEventListener('click', () => {
    if (onboardStep < totalOnboardSteps) {
      if (onboardStep === 3) {
        // Collect parameter inputs to populate Vow template
        populateVowContract();
      }
      onboardStep++;
      updateOnboardingStep();
      Synth.playTap();
    } else {
      // Step 4 Vow submission check signature exists
      if (signatureCoordinates.length < 3) {
        // Inform user to sign
        Synth.playFail();
        alert('Signature required. Draw on the commit pad to bind contract.');
        return;
      }
      completeOnboarding();
    }
  });

  prevBtn.addEventListener('click', () => {
    if (onboardStep > 1) {
      onboardStep--;
      updateOnboardingStep();
      Synth.playTap();
    }
  });

  // Main navigation tab click handlers
  document.querySelectorAll('.bottom-nav .nav-item').forEach(btn => {
    btn.addEventListener('click', (e) => {
      const targetTab = btn.getAttribute('data-target');
      switchTab(targetTab);
      Synth.playTap();
    });
  });

  // Settings persistent panels
  document.getElementById('open-settings-btn').addEventListener('click', () => {
    document.getElementById('settings-panel').classList.add('active');
    Synth.playTap();
  });

  document.getElementById('close-settings-btn').addEventListener('click', () => {
    document.getElementById('settings-panel').classList.remove('active');
    Synth.playTap();
  });

  document.getElementById('save-settings-btn').addEventListener('click', () => {
    // Commit adjustments
    state.userProfile.name = document.getElementById('settings-username').value;
    // Password updates simulated
    document.getElementById('header-username').textContent = state.userProfile.name;
    document.getElementById('header-avatar').textContent = state.userProfile.name.charAt(0).toUpperCase();
    document.getElementById('settings-panel').classList.remove('active');
    Synth.playSuccess();
    DB.save();
  });

  // Storage and Sync toggle simulation (Epic 5 section 5)
  const syncToggle = document.getElementById('storage-sync-toggle');
  syncToggle.addEventListener('change', () => {
    const isCloud = syncToggle.checked;
    state.userProfile.storageMode = isCloud ? 'cloud' : 'local';
    
    const title = document.getElementById('storage-mode-title');
    const desc = document.getElementById('storage-mode-desc');
    const syncRow = document.getElementById('sync-status-row');
    const syncStatusText = document.getElementById('cloud-sync-status-text');
    const syncIndicator = document.getElementById('cloud-sync-indicator');

    if (isCloud) {
      title.textContent = "Data Topology: Cloud sync Grid";
      desc.textContent = "Synchronized via Cloud Functions";
      syncRow.style.opacity = '1';
      syncStatusText.textContent = "Syncing logs to Firebase Firestore...";
      syncIndicator.textContent = "SYNCING";
      syncIndicator.style.color = "var(--neon-blue)";
      
      Synth.playGlitch(); // Sci-fi network audio cue

      setTimeout(() => {
        syncStatusText.textContent = "Firebase database backups intact.";
        syncIndicator.textContent = "SYNCED";
        syncIndicator.style.color = "var(--emerald-success)";
        Synth.playSuccess();
      }, 2000);
    } else {
      title.textContent = "Database Storage Mode";
      desc.textContent = "Offline Room Engine";
      syncRow.style.opacity = '0.5';
      syncStatusText.textContent = "Inactive";
      syncIndicator.textContent = "OFFLINE";
      syncIndicator.style.color = "var(--text-dim)";
      Synth.playTap();
    }
    DB.save();
  });

  // Fundamental Card click handlers for mini-modal adjustments (Section A)
  const bindFundamentalModal = (cardId, key, label) => {
    document.getElementById(cardId).addEventListener('click', () => {
      Synth.playTap();
      const obj = state.fundamentals[key];
      document.getElementById('fundamental-modal-title').textContent = `Sync ${label} parameters`;
      document.getElementById('fundamental-modal-input-val').value = obj.value;
      document.getElementById('fundamental-modal-input-target').value = obj.target;
      
      const overlay = document.getElementById('fundamental-edit-overlay');
      overlay.classList.add('show');

      // Bind Save actions
      const saveBtn = document.getElementById('fundamental-modal-save');
      const cancelBtn = document.getElementById('fundamental-modal-cancel');
      
      const cleanup = () => {
        overlay.classList.remove('show');
        saveBtn.replaceWith(saveBtn.cloneNode(true));
        cancelBtn.replaceWith(cancelBtn.cloneNode(true));
      };

      document.getElementById('fundamental-modal-save').addEventListener('click', () => {
        const val = parseFloat(document.getElementById('fundamental-modal-input-val').value);
        const tgt = parseFloat(document.getElementById('fundamental-modal-input-target').value);
        if (!isNaN(val) && !isNaN(tgt)) {
          state.fundamentals[key].value = val;
          state.fundamentals[key].target = tgt;
          updateFundamentalsLayout();
          Synth.playSuccess();
          DB.save();
        }
        cleanup();
      });

      document.getElementById('fundamental-modal-cancel').addEventListener('click', () => {
        Synth.playTap();
        cleanup();
      });
    });
  };

  bindFundamentalModal('fundamental-water', 'water', 'Hydration');
  bindFundamentalModal('fundamental-sleep', 'sleep', 'Sleep cycles');
  bindFundamentalModal('fundamental-calories', 'calories', 'Metabolic intake');

  // Swipe Card routines (Tinder-style epic 4)
  document.getElementById('open-tinder-selector-btn').addEventListener('click', () => {
    openTinderSelectionOverlay();
  });

  // Split-screen back buttons
  document.getElementById('close-split-view-btn').addEventListener('click', () => {
    document.getElementById('split-screen-view').classList.remove('active');
    Synth.playTap();
  });

  // Market Streak Protector Purchase (Duolingo system)
  document.getElementById('buy-streak-token-btn').addEventListener('click', () => {
    if (state.currency.points >= 50) {
      state.currency.points -= 50;
      state.currency.streakTokens += 1;
      updateHeaderStats();
      document.getElementById('market-tokens-owned').textContent = `Owned tokens: ${state.currency.streakTokens}`;
      Synth.playSuccess();
      DB.save();
    } else {
      Synth.playFail();
      alert('AP balance insufficient. Log routines to recover AURA Points.');
    }
  });

  // Market milestone claims
  document.getElementById('claim-milestone-btn').addEventListener('click', () => {
    const claimBtn = document.getElementById('claim-milestone-btn');
    if (state.claimedMilestone) return;

    // Check if streak on smoke-free tracker >= 30 days
    const activeBadHabit = state.habits.find(h => h.category === 'bad');
    if (activeBadHabit && activeBadHabit.streak >= 30) {
      state.claimedMilestone = true;
      state.currency.gems += 10;
      updateHeaderStats();
      claimBtn.textContent = "Claimed";
      claimBtn.classList.add('claimed');
      Synth.playSuccess();
      DB.save();
    } else {
      Synth.playFail();
      alert('RPG criteria unfulfilled. Target Bad Habit streak must reach 30 days (Current: ' + (activeBadHabit ? activeBadHabit.streak : 0) + '/30).');
    }
  });

  // Premium Offerings Purchasing Simulation
  document.querySelectorAll('.store-offer-card').forEach(card => {
    card.addEventListener('click', () => {
      const tier = card.getAttribute('data-tier');
      const gems = parseInt(card.getAttribute('data-gems'));
      const price = card.getAttribute('data-price');
      
      Synth.playSuccess();
      const confirmBuy = confirm(`Initiate INR Google Play Checkout for Tier ${tier}?\nExchange: ₹${price} for +${gems} AURA GEMS`);
      if (confirmBuy) {
        state.currency.gems += gems;
        updateHeaderStats();
        Synth.playSuccess();
        DB.save();
      }
    });
  });
}

function updateOnboardingStep() {
  // Hide all step cards
  for (let i = 1; i <= totalOnboardSteps; i++) {
    document.getElementById(`onboard-step-${i}`).classList.add('hidden');
  }
  
  // Show active step
  document.getElementById(`onboard-step-${onboardStep}`).classList.remove('hidden');

  // Handle footer buttons
  const prevBtn = document.getElementById('onboard-prev-btn');
  const nextBtn = document.getElementById('onboard-next-btn');

  if (onboardStep === 1) {
    prevBtn.classList.add('hidden');
  } else {
    prevBtn.classList.remove('hidden');
  }

  if (onboardStep === totalOnboardSteps) {
    nextBtn.textContent = 'Cement Vow';
  } else {
    nextBtn.textContent = 'Continue';
  }

  // Update progress bar
  const progressPercent = (onboardStep / totalOnboardSteps) * 100;
  document.getElementById('onboarding-progress').style.width = `${progressPercent}%`;

  if (onboardStep === 4 && sigCanvas) {
    // Redraw signature pad coordinates since dimensions might adjust
    sigCanvas.width = sigCanvas.offsetWidth;
    sigCanvas.height = sigCanvas.offsetHeight;
    sigCtx.strokeStyle = 'var(--neon-blue)';
    sigCtx.lineWidth = 3;
    sigCtx.lineCap = 'round';
    sigCtx.lineJoin = 'round';
  }
}

function populateVowContract() {
  const name = document.getElementById('user-name').value || 'Aura Seeker';
  
  // Additions multi-select strings
  const additions = [];
  document.querySelectorAll('#addiction-options .multi-card.selected').forEach(el => {
    additions.push(el.getAttribute('data-value'));
  });
  const additionsStr = additions.join(', ') || 'physical vices';

  document.getElementById('vow-placeholder-name').textContent = name.toUpperCase();
  document.getElementById('vow-placeholder-addictions').textContent = additionsStr;
}

function completeOnboarding() {
  // Retrieve parameters
  const name = document.getElementById('user-name').value || 'Aura Seeker';
  const age = document.querySelector('#age-options .select-card.selected').getAttribute('data-value');
  const gender = document.querySelector('#gender-options .select-card.selected').getAttribute('data-value');
  const qol = document.querySelector('#qol-options .select-card.selected').getAttribute('data-value');
  
  const focus = [];
  document.querySelectorAll('#focus-options .multi-card.selected').forEach(el => {
    focus.push(el.getAttribute('data-value'));
  });
  
  const friction = [];
  document.querySelectorAll('#friction-options .multi-card.selected').forEach(el => {
    friction.push(el.getAttribute('data-value'));
  });
  
  const addictions = [];
  document.querySelectorAll('#addiction-options .multi-card.selected').forEach(el => {
    additions.push(el.getAttribute('data-value'));
  });
  
  const challenge = document.querySelector('#challenge-options .select-card.selected').getAttribute('data-value');
  const antiIdentity = document.getElementById('anti-identity-input').value;

  // Process data payload to calculate attributes baseline values
  let wisdom = 30, discipline = 30, confidence = 30, strength = 30, focusVal = 30;

  if (focus.includes('Discipline')) discipline += 20;
  if (focus.includes('Mental')) wisdom += 15;
  if (focus.includes('Fitness')) strength += 20;
  if (focus.includes('Career')) focusVal += 15;
  if (focus.includes('Social')) confidence += 15;

  if (friction.includes('Procrastination')) discipline -= 10;
  if (friction.includes('LowEnergy')) strength -= 5;
  if (friction.includes('Distraction')) focusVal -= 10;

  if (challenge === 'max') {
    discipline += 10;
    focusVal += 10;
  } else if (challenge === 'gentle') {
    discipline -= 5;
  }

  // Bind values to state
  state.firstProvision = false;
  state.userProfile = {
    name, age, gender, qol,
    focusQuadrants: focus,
    frictionPoints: friction,
    addictions,
    challengeThreshold: challenge,
    antiIdentity,
    vowSignature: signatureCoordinates,
    storageMode: 'local',
    email: 'aura.seeker@firebase.net'
  };

  state.attributes = {
    Wisdom: Math.max(10, wisdom),
    Confidence: Math.max(10, confidence),
    Strength: Math.max(10, strength),
    Discipline: Math.max(10, discipline),
    Focus: Math.max(10, focusVal)
  };

  // Re-populate default habits based on selected addictions
  state.habits = [];
  
  // Set default core water metric levels
  state.fundamentals.water = { value: 2.0, target: challenge === 'max' ? 5.0 : 3.5, unit: 'L' };
  
  // Dynamic Bad Habits from addictions
  additions.forEach(addiction => {
    state.habits.push({
      id: addiction,
      name: `${addiction} Abstinence`,
      desc: `Eradicate active dependency on ${addiction}.`,
      type: 'binary',
      category: 'bad',
      streak: 0,
      history: Array(90).fill('good-done'), // 90 days grid
      currentProgress: 0,
      xpPenalty: { Discipline: 5, Focus: 4, Wisdom: 3 },
      pointsPenalty: 20
    });
  });

  // Set default good habit hydration tracker
  state.habits.push({
    id: 'Hydration',
    name: 'Hydrate Level routine',
    desc: 'Maintains biological hydration metrics. Press and hold to level volume.',
    type: 'metric',
    category: 'good',
    streak: 0,
    history: Array(90).fill('undone'),
    currentProgress: 0,
    targetLimit: challenge === 'max' ? 5.0 : 3.5,
    unit: 'L',
    xpReward: { Discipline: 2, Focus: 2 }
  });

  // Trigger high-fidelity anime contract validation sound
  Synth.playSuccess();
  
  // Hide onboarding wizard, show application
  document.getElementById('onboarding-wizard').classList.add('hidden');
  document.getElementById('app-layout').classList.remove('hidden');
  
  // Initialize and save state
  initApplicationViews();
  DB.save();
}

// APPLICATION CORE OPERATIONS
function initApplicationViews() {
  document.getElementById('header-username').textContent = state.userProfile.name;
  document.getElementById('header-avatar').textContent = state.userProfile.name.charAt(0).toUpperCase();
  document.getElementById('settings-username').value = state.userProfile.name;
  
  // Setup cloud storage simulation UI if active
  const syncToggle = document.getElementById('storage-sync-toggle');
  if (state.userProfile.storageMode === 'cloud') {
    syncToggle.checked = true;
    document.getElementById('storage-mode-title').textContent = "Data Topology: Cloud sync Grid";
    document.getElementById('storage-mode-desc').textContent = "Synchronized via Cloud Functions";
    document.getElementById('sync-status-row').style.opacity = '1';
    document.getElementById('cloud-sync-status-text').textContent = "Firebase database backups intact.";
    document.getElementById('cloud-sync-indicator').textContent = "SYNCED";
    document.getElementById('cloud-sync-indicator').style.color = "var(--emerald-success)";
  } else {
    syncToggle.checked = false;
  }

  updateHeaderStats();
  updateFundamentalsLayout();
  renderHabitCards();
  renderFoldersGallery();
  renderRadarChart();
  
  // Set anti-identity text in analytics
  document.getElementById('analytics-anti-identity-text').textContent = `"${state.userProfile.antiIdentity || 'No Anti-identity statement formulated.'}"`;
}

function updateHeaderStats() {
  const pointsVal = document.getElementById('stat-aura-points');
  const pointsTag = document.getElementById('header-points-tag');
  
  // Point values can drop below zero (deficit mode)
  const currentPoints = state.currency.points;
  pointsVal.textContent = `${currentPoints} AP`;
  
  if (currentPoints < 0) {
    pointsTag.classList.add('negative');
  } else {
    pointsTag.classList.remove('negative');
  }

  document.getElementById('stat-aura-gems').textContent = `${state.currency.gems} AG`;
}

function updateFundamentalsLayout() {
  // Water
  const water = state.fundamentals.water;
  document.getElementById('val-water').textContent = `${water.value.toFixed(1)} L`;
  document.getElementById('target-water').textContent = `Target: ${water.target.toFixed(1)}L`;
  
  // Animate water glass filling
  const percent = Math.min(100, (water.value / water.target) * 100);
  const path = document.getElementById('water-sprite-fill');
  if (path) {
    // Modify path opacity or transform slightly to reflect full state
    path.style.opacity = `${0.3 + (percent / 100) * 0.6}`;
  }

  // Sleep
  const sleep = state.fundamentals.sleep;
  document.getElementById('val-sleep').textContent = `${sleep.value.toFixed(1)} h`;
  document.getElementById('target-sleep').textContent = `Target: ${sleep.target.toFixed(1)}h`;

  // Calories
  const cals = state.fundamentals.calories;
  document.getElementById('val-calories').textContent = `${cals.value} k`;
  document.getElementById('target-calories').textContent = `Target: ${cals.target}k`;
}

// SWITCH TABS
function switchTab(tabId) {
  document.querySelectorAll('.tab-section').forEach(sec => sec.classList.add('hidden'));
  document.getElementById(tabId).classList.remove('hidden');

  document.querySelectorAll('.bottom-nav .nav-item').forEach(btn => {
    btn.classList.remove('active');
    if (btn.getAttribute('data-target') === tabId) {
      btn.classList.add('active');
    }
  });

  // Perform necessary redraws when entering specific tabs
  if (tabId === 'tab-analytics') {
    renderRadarChart();
  }
}

// EPIC 3: HABIT ENGINE & ADVANCED GESTURE BINDINGS
function renderHabitCards() {
  const container = document.getElementById('dashboard-habit-list');
  container.innerHTML = '';

  if (state.habits.length === 0) {
    container.innerHTML = `<div style="text-align: center; color: var(--text-dim); padding: 30px; font-size: 0.9rem;">No routines active. Tap the FAB to inject AI recommendations.</div>`;
    return;
  }

  state.habits.forEach(habit => {
    const card = document.createElement('article');
    card.className = `habit-card ${
      habit.category === 'bad' ? 'habit-card-glow-crimson' : 
      habit.type === 'metric' ? 'habit-card-glow-purple' : 'habit-card-glow-blue'
    }`;
    card.setAttribute('data-id', habit.id);

    // Dynamic sprite vectors based on category/type
    let spriteSvg = '';
    if (habit.category === 'bad') {
      // Corrupt shadow figure
      spriteSvg = `<svg class="habit-sprite" viewBox="0 0 100 100">
        <circle cx="50" cy="50" r="35" fill="none" stroke="var(--crimson-relapse)" stroke-width="2" />
        <path d="M30,30 L70,70 M70,30 L30,70" stroke="var(--crimson-relapse)" stroke-width="3" />
      </svg>`;
    } else if (habit.type === 'metric') {
      // Sliders / Levels
      spriteSvg = `<svg class="habit-sprite" viewBox="0 0 100 100">
        <rect x="25" y="20" width="10" height="60" fill="var(--cyber-amethyst)" opacity="0.6"/>
        <rect x="45" y="40" width="10" height="40" fill="var(--cyber-amethyst)"/>
        <rect x="65" y="10" width="10" height="70" fill="var(--cyber-amethyst)" opacity="0.3"/>
      </svg>`;
    } else {
      // Core checkin shield
      spriteSvg = `<svg class="habit-sprite" viewBox="0 0 100 100">
        <polygon points="50,15 85,30 85,60 50,85 15,60 15,30" fill="none" stroke="var(--neon-blue)" stroke-width="2"/>
        <polyline points="35,48 45,58 65,38" fill="none" stroke="var(--neon-blue)" stroke-width="3" />
      </svg>`;
    }

    const todayLog = habit.history[89]; // index 89 is today
    const isDone = todayLog === 'good-done';
    const isRelapsed = todayLog === 'bad-relapsed';

    let statusText = 'Not Done';
    let statusClass = 'pending';
    if (isDone) {
      statusText = 'Complete';
      statusClass = 'done';
    } else if (isRelapsed) {
      statusText = 'Relapsed';
      statusClass = 'done'; // Used as styled completed state
    }

    let completionMeta = '';
    if (habit.type === 'metric') {
      completionMeta = `${habit.currentProgress.toFixed(1)} / ${habit.targetLimit.toFixed(1)} ${habit.unit}`;
    } else {
      completionMeta = habit.category === 'bad' ? 'Absence tracker' : 'Binary do/not-do';
    }

    card.innerHTML = `
      <div class="habit-card-main">
        <div class="habit-card-left">
          <div class="habit-sprite-circle">
            ${spriteSvg}
          </div>
          <div class="habit-info">
            <h4 class="habit-name">${habit.name}</h4>
            <div class="habit-meta-tags">
              <span class="habit-tag type-${habit.type}">${habit.type}</span>
              <span class="habit-tag category-${habit.category}">${habit.category}</span>
              <span class="habit-streak">⚡ ${habit.streak} day streak</span>
            </div>
          </div>
        </div>
        <div class="habit-card-right">
          <span style="font-size: 0.75rem; color: var(--text-secondary); margin-right: 8px;">${completionMeta}</span>
          <span class="habit-status-badge ${statusClass}">${statusText}</span>
        </div>
      </div>

      <!-- UNDO OVERLAY FOR BINARY (5s circular wait) -->
      <div class="undo-radial-overlay" id="undo-overlay-${habit.id}">
        <svg class="radial-progress-svg">
          <circle class="radial-circle-bg" cx="25" cy="25" r="20" />
          <circle class="radial-circle-fill" id="radial-circle-fill-${habit.id}" cx="25" cy="25" r="20" />
        </svg>
        <span class="undo-text">Hold to Abort Logging</span>
      </div>
    `;

    container.appendChild(card);
    bindGestureListeners(card, habit);
  });
}

function bindGestureListeners(card, habit) {
  let doubleTapTimer = null;
  let holdTimer = null;
  let holdStartTime = 0;
  let isHolding = false;
  let undoInterval = null;
  let undoProgress = 0;

  // Touch and mouse common handlers
  const startAction = (e) => {
    // Abort if click target is within already active overlay
    if (e.target.closest('.undo-radial-overlay')) return;
    
    isHolding = true;
    holdStartTime = Date.now();
    
    // Setup gesture tracking based on mode
    if (habit.type === 'binary') {
      const todayLog = habit.history[89];
      const isLogged = todayLog === 'good-done' || todayLog === 'bad-relapsed';

      if (isLogged) {
        // Press-and-hold for 5 seconds to UNDO
        holdTimer = setTimeout(() => {
          triggerBinaryUndoCountdown(habit);
        }, 300); // Small threshold to confirm intent
      }
    } else if (habit.type === 'metric') {
      // Press-and-hold for 3 seconds to LEVEL UP Slider
      holdTimer = setTimeout(() => {
        triggerMetricLeveler(habit);
      }, 1000); // Simulating Compose press hold parameters
    }
  };

  const endAction = () => {
    isHolding = false;
    clearTimeout(holdTimer);
    
    if (undoInterval) {
      clearInterval(undoInterval);
      undoInterval = null;
      undoProgress = 0;
      const overlay = document.getElementById(`undo-overlay-${habit.id}`);
      if (overlay) overlay.classList.remove('active');
    }
  };

  card.addEventListener('mousedown', startAction);
  card.addEventListener('mouseup', endAction);
  card.addEventListener('mouseleave', endAction);

  card.addEventListener('touchstart', (e) => {
    startAction(e);
  });
  card.addEventListener('touchend', endAction);

  // DOUBLE-TAP GESTURE DETECT (Epic 3 Section B)
  card.addEventListener('click', (e) => {
    if (e.target.closest('.undo-radial-overlay')) return;
    
    const now = Date.now();
    if (!doubleTapTimer) {
      doubleTapTimer = setTimeout(() => {
        doubleTapTimer = null;
        // Simple tap logic if necessary
      }, 300); // 300ms window
    } else {
      clearTimeout(doubleTapTimer);
      doubleTapTimer = null;
      // Double tap triggered
      triggerDoubleTapComplete(habit);
    }
  });
}

function triggerDoubleTapComplete(habit) {
  const todayLog = habit.history[89];
  if (todayLog === 'good-done' || todayLog === 'bad-relapsed') {
    // Already logged. Long-press required to undo
    return;
  }

  if (habit.category === 'good') {
    // Good Habit complete
    habit.history[89] = 'good-done';
    habit.streak += 1;
    state.currency.points += 15; // AP Gain
    
    // XP rewards applied
    if (habit.xpReward) {
      Object.keys(habit.xpReward).forEach(attr => {
        state.attributes[attr] = Math.min(100, state.attributes[attr] + habit.xpReward[attr]);
      });
    }

    Synth.playSuccess();
  } else if (habit.category === 'bad') {
    // Bad Habit RELAPSE trigger (Epic 3 Section C)
    habit.history[89] = 'bad-relapsed';
    habit.streak = 0; // Reset streak
    
    const penalty = habit.pointsPenalty || 15;
    state.currency.points -= penalty; // Deduct points immediately
    
    // Deficit punishment XP applied
    if (habit.xpPenalty) {
      Object.keys(habit.xpPenalty).forEach(attr => {
        state.attributes[attr] = Math.max(1, state.attributes[attr] - habit.xpPenalty[attr]);
      });
    }

    Synth.playFail();
  }

  renderHabitCards();
  updateHeaderStats();
  DB.save();
}

// 5-SECOND HOLD UNDO (Epic 3 Section B)
function triggerBinaryUndoCountdown(habit) {
  const overlay = document.getElementById(`undo-overlay-${habit.id}`);
  const fillCircle = document.getElementById(`radial-circle-fill-${habit.id}`);
  
  if (!overlay || !fillCircle) return;
  overlay.classList.add('active');

  let elapsed = 0;
  const total = 5000; // 5 seconds
  const step = 100;
  
  const interval = setInterval(() => {
    elapsed += step;
    
    // Calculate circular SVG progress offset
    // stroke-dasharray is 126
    const offset = 126 - (elapsed / total) * 126;
    fillCircle.style.strokeDashoffset = offset;
    
    Synth.playTick(); // Tick feedback

    if (elapsed >= total) {
      clearInterval(interval);
      overlay.classList.remove('active');
      undoBinaryLogging(habit);
    }
  }, step);

  // Bind cancel triggers to clear the interval
  const cancelUndo = () => {
    clearInterval(interval);
    overlay.classList.remove('active');
    Synth.playTap();
  };

  overlay.addEventListener('mouseup', cancelUndo);
  overlay.addEventListener('touchend', cancelUndo);
}

function undoBinaryLogging(habit) {
  const previousLog = habit.history[89];
  habit.history[89] = 'undone'; // Reset status

  if (previousLog === 'good-done') {
    habit.streak = Math.max(0, habit.streak - 1);
    state.currency.points = Math.max(0, state.currency.points - 15);
    
    // Reverse XP
    if (habit.xpReward) {
      Object.keys(habit.xpReward).forEach(attr => {
        state.attributes[attr] = Math.max(1, state.attributes[attr] - habit.xpReward[attr]);
      });
    }
  } else if (previousLog === 'bad-relapsed') {
    // Restore points and streak
    const penalty = habit.pointsPenalty || 15;
    state.currency.points += penalty;
    habit.streak = 5; // Restore a simulated default streak
    
    // Reverse XP Penalty
    if (habit.xpPenalty) {
      Object.keys(habit.xpPenalty).forEach(attr => {
        state.attributes[attr] = Math.min(100, state.attributes[attr] + habit.xpPenalty[attr]);
      });
    }
  }

  Synth.playGlitch(); // Abort reset feedback
  renderHabitCards();
  updateHeaderStats();
  DB.save();
}

// 3-SECOND HOLD LEVELER SLIDER (Epic 3 Section B)
let activeLevelerHabit = null;

function triggerMetricLeveler(habit) {
  activeLevelerHabit = habit;
  
  const dimmer = document.getElementById('app-dimmer-layout');
  const leveler = document.getElementById('leveler-modal');
  
  document.getElementById('leveler-habit-name').textContent = habit.name;
  
  // Configure initial fill values
  const percent = Math.min(100, (habit.currentProgress / habit.targetLimit) * 100);
  updateLevelerFillUI(percent);

  dimmer.classList.add('active');
  leveler.classList.add('active');
  
  Synth.playGlitch(); // Dynamic backdrop entry audio cues
  
  // Setup vertical drag tracking on the leveler track
  const track = document.getElementById('leveler-track-element');
  
  const handleDrag = (clientY) => {
    const rect = track.getBoundingClientRect();
    // Drag down increases or drag up increases? Drag UP (bottom of track is 100%, top is 0% in client space)
    const relativeY = clientY - rect.top;
    const progressPercent = Math.max(0, Math.min(100, 100 - (relativeY / rect.height) * 100));
    
    updateLevelerFillUI(progressPercent);
    
    // Update calculated values
    const currentVal = (progressPercent / 100) * habit.targetLimit;
    document.getElementById('leveler-display-value').textContent = `${currentVal.toFixed(1)} / ${habit.targetLimit.toFixed(1)} ${habit.unit}`;
    
    if (Math.round(progressPercent) % 5 === 0) {
      Synth.playTick(); // Tick feedback during drag sliding
    }
  };

  const onMouseMove = (e) => {
    handleDrag(e.clientY);
  };

  const onTouchMove = (e) => {
    handleDrag(e.touches[0].clientY);
  };

  const onMouseUp = () => {
    cleanupDragListeners();
  };

  const onTouchEnd = () => {
    cleanupDragListeners();
  };

  const cleanupDragListeners = () => {
    window.removeEventListener('mousemove', onMouseMove);
    window.removeEventListener('mouseup', onMouseUp);
    window.removeEventListener('touchmove', onTouchMove);
    window.removeEventListener('touchend', onTouchEnd);
    
    // Commit the calculated values
    commitLevelerAdjustment();
  };

  // Mouse drag triggers
  track.addEventListener('mousedown', (e) => {
    e.preventDefault();
    window.addEventListener('mousemove', onMouseMove);
    window.addEventListener('mouseup', onMouseUp);
  });

  // Touch drag triggers
  track.addEventListener('touchstart', (e) => {
    e.preventDefault();
    window.addEventListener('touchmove', onTouchMove);
    window.addEventListener('touchend', onTouchEnd);
  });

  // Allow clicking dimmer background to dismiss
  dimmer.addEventListener('click', dismissLeveler);
}

function updateLevelerFillUI(percent) {
  document.getElementById('leveler-fill-element').style.height = `${percent}%`;
  document.getElementById('leveler-thumb-element').style.bottom = `calc(${percent}% - 6px)`;
}

function commitLevelerAdjustment() {
  if (!activeLevelerHabit) return;
  
  const fill = document.getElementById('leveler-fill-element');
  const percent = parseFloat(fill.style.height || '0');
  
  const committedVal = (percent / 100) * activeLevelerHabit.targetLimit;
  activeLevelerHabit.currentProgress = committedVal;

  // If completed, add checkin to matrix index 89
  if (committedVal >= activeLevelerHabit.targetLimit) {
    activeLevelerHabit.history[89] = 'good-done';
    activeLevelerHabit.streak += 1;
    state.currency.points += 10;
    
    // Apply rewards
    if (activeLevelerHabit.xpReward) {
      Object.keys(activeLevelerHabit.xpReward).forEach(attr => {
        state.attributes[attr] = Math.min(100, state.attributes[attr] + activeLevelerHabit.xpReward[attr]);
      });
    }

    Synth.playSuccess();
  } else {
    activeLevelerHabit.history[89] = 'undone';
  }

  // Sync back to water fundamental metrics if water card was updated
  if (activeLevelerHabit.id === 'Hydration') {
    state.fundamentals.water.value = committedVal;
    updateFundamentalsLayout();
  }

  dismissLeveler();
  renderHabitCards();
  updateHeaderStats();
  DB.save();
}

function dismissLeveler() {
  document.getElementById('app-dimmer-layout').classList.remove('active');
  document.getElementById('leveler-modal').classList.remove('active');
  activeLevelerHabit = null;
  Synth.playTap();
}

// EPIC 4: PROGRESS FOLDERS & DUAL-TRACK SPLITTING VISUALIZER
const FOLDERS_DATA = [
  { id: 'health', name: 'Health Refactoring', icon: '🍃' },
  { id: 'mind', name: 'Cognitive Cleanse', icon: '🧘' },
  { id: 'discipline', name: 'Willpower Forge', icon: '⚔️' }
];

function renderFoldersGallery() {
  const container = document.getElementById('folder-gallery-grid');
  container.innerHTML = '';

  FOLDERS_DATA.forEach(folder => {
    const card = document.createElement('div');
    card.className = 'folder-card';
    card.innerHTML = `
      <div class="folder-icon-wrapper">${folder.icon}</div>
      <div class="folder-name">${folder.name}</div>
      <div class="folder-count">2 Linked Tracks</div>
    `;
    
    container.appendChild(card);

    // Double-tap grid folder card to open the split screen dual tracks view
    let tapTimer = null;
    card.addEventListener('click', () => {
      if (!tapTimer) {
        tapTimer = setTimeout(() => {
          tapTimer = null;
        }, 300);
      } else {
        clearTimeout(tapTimer);
        tapTimer = null;
        openSplitScreenDualTrack(folder);
      }
    });
  });
}

let activeFolderId = '';

function openSplitScreenDualTrack(folder) {
  activeFolderId = folder.id;
  Synth.playSuccess();

  const splitView = document.getElementById('split-screen-view');
  document.getElementById('split-folder-title').textContent = `Folder: ${folder.name}`;

  // Find linked good/bad habits to display side by side
  // Default fallback links for simulation
  const badHabit = state.habits.find(h => h.category === 'bad') || state.habits[0];
  const goodHabit = state.habits.find(h => h.category === 'good') || state.habits[1];

  document.getElementById('split-bad-habit-name').textContent = badHabit ? badHabit.name : 'Smoking abstaining';
  document.getElementById('split-good-habit-name').textContent = goodHabit ? goodHabit.name : 'Hydration limits';

  // Streaks
  document.getElementById('split-bad-streak-counter').textContent = `${badHabit ? badHabit.streak : 0} days relapse-free`;
  document.getElementById('split-good-streak-counter').textContent = `${goodHabit ? goodHabit.streak : 0} days clean`;

  // Render 90-day grids
  renderDotMatrix('bad-dot-matrix', badHabit);
  renderDotMatrix('good-dot-matrix', goodHabit);

  splitView.classList.add('active');
}

// 90-DAY CALENDAR DOT MATRIX GRID mapping
function renderDotMatrix(containerId, habit) {
  const container = document.getElementById(containerId);
  container.innerHTML = '';

  if (!habit) return;

  // Loop through 90 days grid
  for (let idx = 0; idx < 90; idx++) {
    const dot = document.createElement('div');
    dot.className = 'matrix-dot';
    
    // Status mappings
    const status = habit.history[idx];
    if (status === 'good-done') {
      dot.classList.add('good-done');
    } else if (status === 'bad-relapsed') {
      dot.classList.add('bad-relapsed');
    } else if (status === 'skipped') {
      dot.classList.add('skipped');
    }

    // Mark future slots as un-editable
    if (idx === 89) {
      dot.style.border = '1px solid var(--neon-blue)'; // Highlight today
    }

    // RETROACTIVE LOGGING CLICK TRIGGER (Epic 4 Grid override)
    dot.addEventListener('click', () => {
      Synth.playTap();
      openRetroactiveEditModal(habit, idx);
    });

    container.appendChild(dot);
  }
}

// RETROACTIVE DIAL MODAL
function openRetroactiveEditModal(habit, index) {
  const overlay = document.getElementById('retro-edit-overlay');
  overlay.classList.add('show');
  
  document.getElementById('retro-date-label').textContent = `Sync compliance: Day ${index + 1} parameters`;
  document.getElementById('retro-status-select').value = habit.history[index] || 'undone';

  const saveBtn = document.getElementById('retro-modal-save');
  const cancelBtn = document.getElementById('retro-modal-cancel');

  const cleanup = () => {
    overlay.classList.remove('show');
    saveBtn.replaceWith(saveBtn.cloneNode(true));
    cancelBtn.replaceWith(cancelBtn.cloneNode(true));
  };

  document.getElementById('retro-modal-save').addEventListener('click', () => {
    const selectedStatus = document.getElementById('retro-status-select').value;
    
    // Apply retroactive override changes
    const previousStatus = habit.history[index];
    habit.history[index] = selectedStatus;

    // Recalculate streak metrics and points based on state shifts
    if (previousStatus !== selectedStatus) {
      if (selectedStatus === 'good-done') {
        state.currency.points += 10;
        habit.streak += 1;
      } else if (selectedStatus === 'bad-relapsed') {
        state.currency.points = Math.max(0, state.currency.points - 10);
        habit.streak = 0;
      }
      
      // Update layouts
      updateHeaderStats();
      if (activeFolderId) {
        const folder = FOLDERS_DATA.find(f => f.id === activeFolderId);
        openSplitScreenDualTrack(folder);
      }
      renderHabitCards();
      Synth.playSuccess();
      DB.save();
    }
    cleanup();
  });

  document.getElementById('retro-modal-cancel').addEventListener('click', () => {
    Synth.playTap();
    cleanup();
  });
}

// EPIC 5: DYNAMIC SVG RADAR CHART
function renderRadarChart() {
  const valueArea = document.getElementById('radar-value-area');
  if (!valueArea) return;

  const attrs = ['Discipline', 'Wisdom', 'Strength', 'Focus', 'Confidence'];
  const maxVal = 100;
  const center = 150;
  const radius = 140; // Pentagonal radius boundaries

  // Coordinate angles on 5-axis
  const angles = [
    -Math.PI / 2,                  // Discipline (Top)
    -Math.PI / 2 + (2 * Math.PI) / 5, // Wisdom (Top Right)
    -Math.PI / 2 + (4 * Math.PI) / 5, // Strength (Bottom Right)
    -Math.PI / 2 + (6 * Math.PI) / 5, // Focus (Bottom Left)
    -Math.PI / 2 + (8 * Math.PI) / 5  // Confidence (Top Left)
  ];

  const points = angles.map((angle, idx) => {
    const attrKey = attrs[idx];
    const score = state.attributes[attrKey] || 30;
    
    // Calculate coordinate vectors
    const factor = score / maxVal;
    const x = center + radius * factor * Math.cos(angle);
    const y = center + radius * factor * Math.sin(angle);
    
    // Sync numerical bars and numeric layouts as well
    const fillBar = document.getElementById(`fill-${attrKey.toLowerCase()}`);
    const valText = document.getElementById(`val-${attrKey.toLowerCase()}`);
    if (fillBar) fillBar.style.width = `${score}%`;
    if (valText) valText.textContent = `Lv. ${score}`;

    return `${x},${y}`;
  });

  // Inject coordinate points into SVG polygon overlay
  valueArea.setAttribute('points', points.join(' '));
}

// TINDER-STYLE REPLACEMENT SELECTION POPUPS (Epic 4)
let activeSwipeCardData = null;

function openTinderSelectionOverlay() {
  // Find a recommended habit linked to an active bad habit
  const linkedRecommended = RECOMMENDED_REPLACEMENTS.find(rec => {
    // Check if addiction exists in profile and good habit is not already in active list
    const hasAddiction = state.userProfile.addictions.includes(rec.targetHabitId);
    const alreadyAdopted = state.habits.some(h => h.id === rec.id);
    return hasAddiction && !alreadyAdopted;
  }) || RECOMMENDED_REPLACEMENTS[0];

  activeSwipeCardData = linkedRecommended;

  const overlay = document.getElementById('tinder-selection-overlay');
  document.getElementById('swipe-card-title').textContent = linkedRecommended.name;
  document.getElementById('swipe-card-desc').textContent = linkedRecommended.desc;

  overlay.classList.add('active');
  Synth.playGlitch(); // Play AI entry sound

  // Bind button actions
  const dismissBtn = document.getElementById('swipe-dismiss-btn');
  const acceptBtn = document.getElementById('swipe-accept-btn');

  const cleanupSwipe = () => {
    overlay.classList.remove('active');
    dismissBtn.replaceWith(dismissBtn.cloneNode(true));
    acceptBtn.replaceWith(acceptBtn.cloneNode(true));
  };

  document.getElementById('swipe-dismiss-btn').addEventListener('click', () => {
    animateSwipeCard('left', cleanupSwipe);
  });

  document.getElementById('swipe-accept-btn').addEventListener('click', () => {
    animateSwipeCard('right', () => {
      // Add replacement routine
      state.habits.push({
        id: linkedRecommended.id,
        name: linkedRecommended.name,
        desc: linkedRecommended.desc,
        type: linkedRecommended.type,
        category: linkedRecommended.category,
        streak: 0,
        history: Array(90).fill('undone'),
        currentProgress: 0,
        targetLimit: 3.5,
        unit: 'L',
        xpReward: linkedRecommended.xpReward
      });
      
      // Award AP for adoption
      state.currency.points += 20;
      updateHeaderStats();
      renderHabitCards();
      Synth.playSuccess();
      DB.save();
      cleanupSwipe();
    });
  });
}

function animateSwipeCard(direction, onComplete) {
  const card = document.getElementById('active-swipe-card');
  const translateAmount = direction === 'left' ? '-150%' : '150%';
  const rotateAmount = direction === 'left' ? '-20deg' : '20deg';

  Synth.playTap();

  card.style.transform = `translate(${translateAmount}, 20px) rotate(${rotateAmount})`;
  card.style.opacity = '0';

  setTimeout(() => {
    // Reset transform styles
    card.style.transform = 'none';
    card.style.opacity = '1';
    onComplete();
  }, 300);
}
