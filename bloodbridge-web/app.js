// DOM Elements
const authModal = document.getElementById('authModal');
const sosModal = document.getElementById('sosModal');
const loginBtn = document.getElementById('loginBtn');
const registerDonorBtn = document.getElementById('registerDonorBtn');
const requestBloodBtn = document.getElementById('requestBloodBtn');
const sosBtn = document.getElementById('sosBtn');
const closeButtons = document.querySelectorAll('.close-modal');
const cancelSos = document.getElementById('cancelSos');
const roleCards = document.querySelectorAll('.role-card');
const extendedProfile = document.getElementById('extendedProfile');
const prescriptionUpload = document.getElementById('prescriptionUpload');
const liveRequests = document.getElementById('liveRequests');

// Mock Data for Live Requests
const requestsData = [
    { bloodGroup: 'O+', hospital: 'City General Hospital', distance: '2.4 km', time: '10 mins ago', urgent: true },
    { bloodGroup: 'A-', hospital: 'Green Valley Medical', distance: '5.1 km', time: '25 mins ago', urgent: false },
    { bloodGroup: 'B+', hospital: 'Care & Cure Clinic', distance: '1.2 km', time: 'Just now', urgent: true },
    { bloodGroup: 'AB-', hospital: 'Metro Trauma Center', distance: '8.7 km', time: '1 hr ago', urgent: false }
];

// Populate Live Requests
function renderRequests() {
    liveRequests.innerHTML = requestsData.map(req => `
        <div class="request-card">
            <div class="req-blood" style="${req.urgent ? 'color: white; background: var(--primary-color);' : ''}">
                ${req.bloodGroup}
            </div>
            <div class="req-info">
                <h4>${req.hospital}</h4>
                <p><i class="fa-solid fa-location-dot"></i> ${req.distance}</p>
                <div class="req-meta">
                    <span style="${req.urgent ? 'color: var(--primary-color);' : 'color: var(--success);'}">
                        <i class="fa-solid ${req.urgent ? 'fa-bolt' : 'fa-clock'}"></i> 
                        ${req.urgent ? 'Urgent' : 'Normal'}
                    </span>
                    <span><i class="fa-solid fa-clock-rotate-left"></i> ${req.time}</span>
                </div>
                <button class="btn-primary" style="padding: 0.4rem 1rem; margin-top: 10px; font-size: 0.8rem;">
                    Accept Request
                </button>
            </div>
        </div>
    `).join('');
}

// Modal Logic
function openAuthModal(role = 'donor') {
    authModal.style.display = 'flex';
    setRole(role);
}

function closeModals() {
    authModal.style.display = 'none';
    sosModal.style.display = 'none';
}

function setRole(role) {
    roleCards.forEach(c => c.classList.remove('active'));
    document.querySelector(`[data-role="${role}"]`).classList.add('active');
    
    if(role === 'donor') {
        extendedProfile.style.display = 'block';
        prescriptionUpload.style.display = 'none';
    } else if (role === 'receiver') {
        extendedProfile.style.display = 'none';
        prescriptionUpload.style.display = 'block';
    } else {
        extendedProfile.style.display = 'none';
        prescriptionUpload.style.display = 'none';
    }
}

// SOS Logic (Simulation)
let sosInterval;
function triggerSOS() {
    sosModal.style.display = 'flex';
    const progressBar = document.getElementById('sosProgressBar');
    const statusText = document.getElementById('sosStatus');
    
    let progress = 0;
    let found = 0;
    
    progressBar.style.width = '0%';
    statusText.innerText = 'Scanning for matches... (0 found)';
    
    sosInterval = setInterval(() => {
        progress += 10;
        progressBar.style.width = `${progress}%`;
        
        if (progress === 40) {
            found = 2;
            statusText.innerText = `Alerting donors... (${found} nearby found)`;
        } else if (progress === 80) {
            found = 5;
            statusText.innerText = `Awaiting response... (${found} eligible donors pinged)`;
        } else if (progress >= 100) {
            clearInterval(sosInterval);
            statusText.innerText = 'Match Found! A donor has accepted your request.';
            statusText.style.color = 'var(--success)';
            statusText.style.fontWeight = 'bold';
            
            setTimeout(() => {
                closeModals();
                alert("Redirecting to Live Tracking Map...");
                statusText.style.color = 'var(--text-light)';
                statusText.style.fontWeight = 'normal';
            }, 3000);
        }
    }, 500);
}

// Event Listeners
loginBtn.addEventListener('click', () => openAuthModal('donor'));
registerDonorBtn.addEventListener('click', () => openAuthModal('donor'));
requestBloodBtn.addEventListener('click', () => openAuthModal('receiver'));
sosBtn.addEventListener('click', triggerSOS);
cancelSos.addEventListener('click', () => {
    clearInterval(sosInterval);
    closeModals();
});

closeButtons.forEach(btn => {
    btn.addEventListener('click', closeModals);
});

roleCards.forEach(card => {
    card.addEventListener('click', () => setRole(card.dataset.role));
});

window.addEventListener('click', (e) => {
    if (e.target === authModal || e.target === sosModal) {
        closeModals();
    }
});

// Auth form submission (mock)
document.getElementById('authForm').addEventListener('submit', (e) => {
    e.preventDefault();
    closeModals();
    alert('Registration successful! Welcome to BloodBridge.');
});

// Init
renderRequests();
