<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Find Your Perfect Companion" />
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />
<jsp:include page="/WEB-INF/jsp/common/navbar.jsp" />
<jsp:include page="/WEB-INF/jsp/common/alerts.jsp" />

<section class="rec-hero-section position-relative overflow-hidden">
    <!-- Cute Floating Paw-Print Decorations -->
    <div class="rec-paw-decorations" aria-hidden="true">
        <span class="rec-paw rec-paw-1"><svg viewBox="0 0 64 64" width="36" height="36" fill="currentColor"><circle cx="16" cy="20" r="6"/><circle cx="28" cy="13" r="6"/><circle cx="40" cy="14" r="6"/><circle cx="50" cy="22" r="6"/><path d="M32 26c-10 0-18 8-18 16 0 6 5 10 11 10 3 0 5-1 7-1s4 1 7 1c6 0 11-4 11-10 0-8-8-16-18-16z"/></svg></span>
        <span class="rec-paw rec-paw-2"><svg viewBox="0 0 64 64" width="44" height="44" fill="currentColor"><circle cx="16" cy="20" r="6"/><circle cx="28" cy="13" r="6"/><circle cx="40" cy="14" r="6"/><circle cx="50" cy="22" r="6"/><path d="M32 26c-10 0-18 8-18 16 0 6 5 10 11 10 3 0 5-1 7-1s4 1 7 1c6 0 11-4 11-10 0-8-8-16-18-16z"/></svg></span>
        <span class="rec-paw rec-paw-3"><i class="bi bi-heart-fill"></i></span>
        <span class="rec-paw rec-paw-4"><svg viewBox="0 0 64 64" width="38" height="38" fill="currentColor"><circle cx="16" cy="20" r="6"/><circle cx="28" cy="13" r="6"/><circle cx="40" cy="14" r="6"/><circle cx="50" cy="22" r="6"/><path d="M32 26c-10 0-18 8-18 16 0 6 5 10 11 10 3 0 5-1 7-1s4 1 7 1c6 0 11-4 11-10 0-8-8-16-18-16z"/></svg></span>
        <span class="rec-paw rec-paw-5"><i class="bi bi-stars"></i></span>
        <span class="rec-paw rec-paw-6"><svg viewBox="0 0 64 64" width="32" height="32" fill="currentColor"><circle cx="16" cy="20" r="6"/><circle cx="28" cy="13" r="6"/><circle cx="40" cy="14" r="6"/><circle cx="50" cy="22" r="6"/><path d="M32 26c-10 0-18 8-18 16 0 6 5 10 11 10 3 0 5-1 7-1s4 1 7 1c6 0 11-4 11-10 0-8-8-16-18-16z"/></svg></span>
    </div>

    <div class="container position-relative" style="z-index: 2;">
        <div class="row justify-content-center text-center">
            <div class="col-lg-8">
                <div class="rec-pastel-pill mb-3">
                    <i class="bi bi-stars"></i> AI-Based Pet Recommendation System
                </div>
                <h1 class="rec-hero-title mb-3">
                    Find Your <span>Perfect Companion</span>
                </h1>
                <p class="rec-hero-subtitle mx-auto mb-4">
                    Answer 7 quick lifestyle questions and our smart compatibility engine will match you with the top available rescue pets suited to your home, schedule, and personality.
                </p>

                <div class="d-flex flex-wrap justify-content-center align-items-center gap-2">
                    <span class="rec-info-chip">
                        <i class="bi bi-shield-check text-success"></i> Real Shelter Pets Only
                    </span>
                    <span class="rec-info-chip">
                        <i class="bi bi-graph-up-arrow text-primary"></i> 100-Point Compatibility Scoring
                    </span>
                    <c:if test="${not empty sessionScope.currentUser}">
                        <span class="rec-info-chip">
                            <i class="bi bi-bookmark-heart text-danger"></i> Preferences Saved to Account
                        </span>
                    </c:if>
                    <button type="button" class="btn btn-sm rec-wishlist-pill-btn" data-bs-toggle="modal" data-bs-target="#wishlistModal">
                        <i class="bi bi-heart-fill text-danger me-1"></i>
                        Wishlist (<span id="globalWishlistCount">${not empty wishlistIds ? wishlistIds.size() : 0}</span>)
                    </button>
                </div>
            </div>
        </div>
    </div>
</section>

<section class="container my-5">
    <div class="row justify-content-center">
        <div class="col-lg-10 col-xl-9">

            <!-- Sticky Interactive Progress Indicator -->
            <div class="rec-progress-card mb-4" id="recProgressCard">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
                    <div class="d-flex align-items-center gap-2">
                        <span class="rec-progress-icon"><svg viewBox="0 0 64 64" width="18" height="18" fill="currentColor"><circle cx="16" cy="20" r="6"/><circle cx="28" cy="13" r="6"/><circle cx="40" cy="14" r="6"/><circle cx="50" cy="22" r="6"/><path d="M32 26c-10 0-18 8-18 16 0 6 5 10 11 10 3 0 5-1 7-1s4 1 7 1c6 0 11-4 11-10 0-8-8-16-18-16z"/></svg></span>
                        <div>
                            <div class="fw-bold text-dark small">Compatibility Profile Progress</div>
                            <div class="text-muted" style="font-size: 0.78rem;" id="recProgressSubtitle">
                                Review or customize all 7 preferences below
                            </div>
                        </div>
                    </div>
                    <span class="rec-progress-badge" id="recProgressText">7 / 7 Ready</span>
                </div>

                <div class="progress rec-progress-track mb-3" role="progressbar" aria-label="Questionnaire progress" aria-valuenow="100" aria-valuemin="0" aria-valuemax="100">
                    <div class="progress-bar rec-progress-fill" id="recProgressBar" style="width: 100%;"></div>
                </div>

                <div class="rec-step-pills" id="recStepPills">
                    <a href="#q-petType" class="rec-step-pill is-complete" data-step="1"><span>1</span> Pet Type</a>
                    <a href="#q-living" class="rec-step-pill is-complete" data-step="2"><span>2</span> Home</a>
                    <a href="#q-time" class="rec-step-pill is-complete" data-step="3"><span>3</span> Time</a>
                    <a href="#q-size" class="rec-step-pill is-complete" data-step="4"><span>4</span> Size</a>
                    <a href="#q-experience" class="rec-step-pill is-complete" data-step="5"><span>5</span> Experience</a>
                    <a href="#q-activity" class="rec-step-pill is-complete" data-step="6"><span>6</span> Activity</a>
                    <a href="#q-age" class="rec-step-pill is-complete" data-step="7"><span>7</span> Age</a>
                </div>
            </div>

            <!-- Interactive Questionnaire Form -->
            <form action="${pageContext.request.contextPath}/recommendations" method="post" id="recommendationForm" class="rec-form-stack">

                <!-- Question 1: Preferred Pet Type (30 pts) -->
                <div class="rec-question-card rec-pastel-peach" id="q-petType" data-question="petType" data-step="1">
                    <div class="rec-question-header">
                        <div class="d-flex align-items-center gap-3">
                            <div class="rec-q-num">1</div>
                            <div>
                                <h4 class="rec-q-title mb-0">What type of companion are you looking for?</h4>
                                <p class="rec-q-hint mb-0">Choose a specific species or stay open to any wonderful match.</p>
                            </div>
                        </div>
                        <span class="rec-weight-badge">30 pts weight</span>
                    </div>

                    <div class="row g-3 mt-1">
                        <div class="col-6 col-md">
                            <label class="rec-option-tile">
                                <input type="radio" name="petType" value="Dog" ${preference.petType == 'Dog' ? 'checked' : ''} required>
                                <span class="rec-option-body">
                                    <span class="rec-option-emoji" aria-hidden="true">&#128054;</span>
                                    <span class="rec-option-label">Dog</span>
                                    <span class="rec-option-sub">Loyal &amp; playful</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-6 col-md">
                            <label class="rec-option-tile">
                                <input type="radio" name="petType" value="Cat" ${preference.petType == 'Cat' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-emoji" aria-hidden="true">&#128049;</span>
                                    <span class="rec-option-label">Cat</span>
                                    <span class="rec-option-sub">Gentle &amp; cozy</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-6 col-md">
                            <label class="rec-option-tile">
                                <input type="radio" name="petType" value="Rabbit" ${preference.petType == 'Rabbit' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-emoji" aria-hidden="true">&#128048;</span>
                                    <span class="rec-option-label">Rabbit</span>
                                    <span class="rec-option-sub">Sweet &amp; quiet</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-6 col-md">
                            <label class="rec-option-tile">
                                <input type="radio" name="petType" value="Bird" ${preference.petType == 'Bird' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-emoji" aria-hidden="true">&#128038;</span>
                                    <span class="rec-option-label">Bird</span>
                                    <span class="rec-option-sub">Cheerful &amp; bright</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-12 col-md">
                            <label class="rec-option-tile">
                                <input type="radio" name="petType" value="Any" ${empty preference.petType or preference.petType == 'Any' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-emoji" aria-hidden="true">&#10024;</span>
                                    <span class="rec-option-label">Any</span>
                                    <span class="rec-option-sub">Surprise me!</span>
                                </span>
                            </label>
                        </div>
                    </div>
                </div>

                <!-- Question 2: Living Arrangement (15 pts) -->
                <div class="rec-question-card rec-pastel-mint" id="q-living" data-question="livingArrangement" data-step="2">
                    <div class="rec-question-header">
                        <div class="d-flex align-items-center gap-3">
                            <div class="rec-q-num">2</div>
                            <div>
                                <h4 class="rec-q-title mb-0">What is your living arrangement?</h4>
                                <p class="rec-q-hint mb-0">Helps us match pets that feel comfortable in your space.</p>
                            </div>
                        </div>
                        <span class="rec-weight-badge">15 pts weight</span>
                    </div>

                    <div class="row g-3 mt-1">
                        <div class="col-md-6">
                            <label class="rec-option-tile rec-option-wide">
                                <input type="radio" name="livingArrangement" value="Apartment" ${empty preference.livingArrangement or preference.livingArrangement == 'Apartment' ? 'checked' : ''} required>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-building"></i></span>
                                    <span>
                                        <span class="rec-option-label d-block">Apartment</span>
                                        <span class="rec-option-sub">Cozy indoor living, balcony or nearby park walks</span>
                                    </span>
                                </span>
                            </label>
                        </div>
                        <div class="col-md-6">
                            <label class="rec-option-tile rec-option-wide">
                                <input type="radio" name="livingArrangement" value="Independent House" ${preference.livingArrangement == 'Independent House' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-house-heart-fill"></i></span>
                                    <span>
                                        <span class="rec-option-label d-block">Independent House</span>
                                        <span class="rec-option-sub">Spacious rooms with outdoor yard or patio access</span>
                                    </span>
                                </span>
                            </label>
                        </div>
                    </div>
                </div>

                <!-- Question 3: Available Time (15 pts) -->
                <div class="rec-question-card rec-pastel-lavender" id="q-time" data-question="availableTime" data-step="3">
                    <div class="rec-question-header">
                        <div class="d-flex align-items-center gap-3">
                            <div class="rec-q-num">3</div>
                            <div>
                                <h4 class="rec-q-title mb-0">How much time can you dedicate daily?</h4>
                                <p class="rec-q-hint mb-0">Includes walks, feeding, play, and quality bonding time.</p>
                            </div>
                        </div>
                        <span class="rec-weight-badge">15 pts weight</span>
                    </div>

                    <div class="row g-3 mt-1">
                        <div class="col-md-4">
                            <label class="rec-option-tile">
                                <input type="radio" name="availableTime" value="1–2 hours" ${preference.availableTime == '1–2 hours' or preference.availableTime == '1-2 hours' ? 'checked' : ''} required>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-clock"></i></span>
                                    <span class="rec-option-label">1–2 hours</span>
                                    <span class="rec-option-sub">Great for independent pets</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-md-4">
                            <label class="rec-option-tile">
                                <input type="radio" name="availableTime" value="3–5 hours" ${empty preference.availableTime or preference.availableTime == '3–5 hours' or preference.availableTime == '3-5 hours' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-clock-history"></i></span>
                                    <span class="rec-option-label">3–5 hours</span>
                                    <span class="rec-option-sub">Balanced daily routine</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-md-4">
                            <label class="rec-option-tile">
                                <input type="radio" name="availableTime" value="More than 5 hours" ${preference.availableTime == 'More than 5 hours' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-sun-fill"></i></span>
                                    <span class="rec-option-label">More than 5 hours</span>
                                    <span class="rec-option-sub">Work-from-home / high care</span>
                                </span>
                            </label>
                        </div>
                    </div>
                </div>

                <!-- Question 4: Preferred Pet Size (15 pts) -->
                <div class="rec-question-card rec-pastel-sky" id="q-size" data-question="petSize" data-step="4">
                    <div class="rec-question-header">
                        <div class="d-flex align-items-center gap-3">
                            <div class="rec-q-num">4</div>
                            <div>
                                <h4 class="rec-q-title mb-0">What pet size do you prefer?</h4>
                                <p class="rec-q-hint mb-0">We evaluate breed and species size to ensure a comfortable fit.</p>
                            </div>
                        </div>
                        <span class="rec-weight-badge">15 pts weight</span>
                    </div>

                    <div class="row g-3 mt-1">
                        <div class="col-6 col-md-3">
                            <label class="rec-option-tile">
                                <input type="radio" name="petSize" value="Small" ${preference.petSize == 'Small' ? 'checked' : ''} required>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-feather"></i></span>
                                    <span class="rec-option-label">Small</span>
                                    <span class="rec-option-sub">Under 20 lbs</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-6 col-md-3">
                            <label class="rec-option-tile">
                                <input type="radio" name="petSize" value="Medium" ${preference.petSize == 'Medium' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-heart"></i></span>
                                    <span class="rec-option-label">Medium</span>
                                    <span class="rec-option-sub">20–50 lbs</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-6 col-md-3">
                            <label class="rec-option-tile">
                                <input type="radio" name="petSize" value="Large" ${preference.petSize == 'Large' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-shield-heart"></i></span>
                                    <span class="rec-option-label">Large</span>
                                    <span class="rec-option-sub">50+ lbs</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-6 col-md-3">
                            <label class="rec-option-tile">
                                <input type="radio" name="petSize" value="Any" ${empty preference.petSize or preference.petSize == 'Any' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-stars"></i></span>
                                    <span class="rec-option-label">Any</span>
                                    <span class="rec-option-sub">No size limit</span>
                                </span>
                            </label>
                        </div>
                    </div>
                </div>

                <!-- Question 5: Previous Experience (10 pts) -->
                <div class="rec-question-card rec-pastel-butter" id="q-experience" data-question="experience" data-step="5">
                    <div class="rec-question-header">
                        <div class="d-flex align-items-center gap-3">
                            <div class="rec-q-num">5</div>
                            <div>
                                <h4 class="rec-q-title mb-0">Do you have previous pet ownership experience?</h4>
                                <p class="rec-q-hint mb-0">First-time adopters are paired with gentle, easy-to-care companions.</p>
                            </div>
                        </div>
                        <span class="rec-weight-badge">10 pts weight</span>
                    </div>

                    <div class="row g-3 mt-1">
                        <div class="col-md-6">
                            <label class="rec-option-tile rec-option-wide">
                                <input type="radio" name="experience" value="Yes" ${preference.experience == 'Yes' ? 'checked' : ''} required>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-award-fill"></i></span>
                                    <span>
                                        <span class="rec-option-label d-block">Yes, I have experience</span>
                                        <span class="rec-option-sub">Comfortable with training, routines &amp; spirited breeds</span>
                                    </span>
                                </span>
                            </label>
                        </div>
                        <div class="col-md-6">
                            <label class="rec-option-tile rec-option-wide">
                                <input type="radio" name="experience" value="No" ${empty preference.experience or preference.experience == 'No' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-emoji-smile-fill"></i></span>
                                    <span>
                                        <span class="rec-option-label d-block">No, I'm a first-time pet parent</span>
                                        <span class="rec-option-sub">Prefer beginner-friendly, gentle &amp; adaptable pets</span>
                                    </span>
                                </span>
                            </label>
                        </div>
                    </div>
                </div>

                <!-- Question 6: Activity Level (10 pts) -->
                <div class="rec-question-card rec-pastel-rose" id="q-activity" data-question="activityLevel" data-step="6">
                    <div class="rec-question-header">
                        <div class="d-flex align-items-center gap-3">
                            <div class="rec-q-num">6</div>
                            <div>
                                <h4 class="rec-q-title mb-0">What is your preferred activity level?</h4>
                                <p class="rec-q-hint mb-0">Match your companion's energy with your daily lifestyle.</p>
                            </div>
                        </div>
                        <span class="rec-weight-badge">10 pts weight</span>
                    </div>

                    <div class="row g-3 mt-1">
                        <div class="col-md-4">
                            <label class="rec-option-tile">
                                <input type="radio" name="activityLevel" value="Low" ${preference.activityLevel == 'Low' ? 'checked' : ''} required>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-cup-hot-fill"></i></span>
                                    <span class="rec-option-label">Low</span>
                                    <span class="rec-option-sub">Calm, cuddly &amp; relaxed</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-md-4">
                            <label class="rec-option-tile">
                                <input type="radio" name="activityLevel" value="Moderate" ${empty preference.activityLevel or preference.activityLevel == 'Moderate' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-bicycle"></i></span>
                                    <span class="rec-option-label">Moderate</span>
                                    <span class="rec-option-sub">Daily walks &amp; playtime</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-md-4">
                            <label class="rec-option-tile">
                                <input type="radio" name="activityLevel" value="High" ${preference.activityLevel == 'High' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-lightning-charge-fill"></i></span>
                                    <span class="rec-option-label">High</span>
                                    <span class="rec-option-sub">Hiking, jogging &amp; adventures</span>
                                </span>
                            </label>
                        </div>
                    </div>
                </div>

                <!-- Question 7: Preferred Pet Age (5 pts) -->
                <div class="rec-question-card rec-pastel-mint" id="q-age" data-question="petAge" data-step="7">
                    <div class="rec-question-header">
                        <div class="d-flex align-items-center gap-3">
                            <div class="rec-q-num">7</div>
                            <div>
                                <h4 class="rec-q-title mb-0">What pet age group do you prefer?</h4>
                                <p class="rec-q-hint mb-0">Every life stage has its own special charm.</p>
                            </div>
                        </div>
                        <span class="rec-weight-badge">5 pts weight</span>
                    </div>

                    <div class="row g-3 mt-1">
                        <div class="col-6 col-md-3">
                            <label class="rec-option-tile">
                                <input type="radio" name="petAge" value="Baby" ${preference.petAge == 'Baby' ? 'checked' : ''} required>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-balloon-heart-fill"></i></span>
                                    <span class="rec-option-label">Baby</span>
                                    <span class="rec-option-sub">Up to 1 year</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-6 col-md-3">
                            <label class="rec-option-tile">
                                <input type="radio" name="petAge" value="Young" ${preference.petAge == 'Young' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-sun"></i></span>
                                    <span class="rec-option-label">Young</span>
                                    <span class="rec-option-sub">2–3 years</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-6 col-md-3">
                            <label class="rec-option-tile">
                                <input type="radio" name="petAge" value="Adult" ${preference.petAge == 'Adult' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-house-check-fill"></i></span>
                                    <span class="rec-option-label">Adult</span>
                                    <span class="rec-option-sub">4+ years</span>
                                </span>
                            </label>
                        </div>
                        <div class="col-6 col-md-3">
                            <label class="rec-option-tile">
                                <input type="radio" name="petAge" value="Any" ${empty preference.petAge or preference.petAge == 'Any' ? 'checked' : ''}>
                                <span class="rec-option-body">
                                    <span class="rec-option-icon"><i class="bi bi-infinity"></i></span>
                                    <span class="rec-option-label">Any</span>
                                    <span class="rec-option-sub">Open to all ages</span>
                                </span>
                            </label>
                        </div>
                    </div>
                </div>

                <!-- Submit Action Bar -->
                <div class="rec-submit-banner d-flex flex-wrap justify-content-between align-items-center gap-3">
                    <div>
                        <h5 class="fw-bold mb-1 text-dark">
                            <i class="bi bi-magic text-success me-1"></i> Ready to meet your best matches?
                        </h5>
                        <p class="small text-muted mb-0">
                            We evaluate live available pets from our rescue shelters and rank your top 5 matches.
                        </p>
                    </div>
                    <div class="d-flex gap-2">
                        <button type="reset" class="btn btn-outline-secondary px-3 py-2" id="recResetBtn">
                            <i class="bi bi-arrow-counterclockwise me-1"></i> Reset
                        </button>
                        <button type="submit" class="btn btn-paw-primary rec-submit-btn px-4 py-2" id="recSubmitBtn">
                            <i class="bi bi-stars me-1"></i> Find My Perfect Companion
                        </button>
                    </div>
                </div>
            </form>
        </div>
    </div>
</section>

<!-- Loading Animation Overlay -->
<div class="rec-loading-overlay" id="recLoadingOverlay" aria-hidden="true" role="status">
    <div class="rec-loading-card text-center">
        <div class="rec-loading-paws mb-3" aria-hidden="true">
            <span><svg viewBox="0 0 64 64" width="32" height="32" fill="currentColor"><circle cx="16" cy="20" r="6"/><circle cx="28" cy="13" r="6"/><circle cx="40" cy="14" r="6"/><circle cx="50" cy="22" r="6"/><path d="M32 26c-10 0-18 8-18 16 0 6 5 10 11 10 3 0 5-1 7-1s4 1 7 1c6 0 11-4 11-10 0-8-8-16-18-16z"/></svg></span>
            <span><svg viewBox="0 0 64 64" width="32" height="32" fill="currentColor"><circle cx="16" cy="20" r="6"/><circle cx="28" cy="13" r="6"/><circle cx="40" cy="14" r="6"/><circle cx="50" cy="22" r="6"/><path d="M32 26c-10 0-18 8-18 16 0 6 5 10 11 10 3 0 5-1 7-1s4 1 7 1c6 0 11-4 11-10 0-8-8-16-18-16z"/></svg></span>
            <span><svg viewBox="0 0 64 64" width="32" height="32" fill="currentColor"><circle cx="16" cy="20" r="6"/><circle cx="28" cy="13" r="6"/><circle cx="40" cy="14" r="6"/><circle cx="50" cy="22" r="6"/><path d="M32 26c-10 0-18 8-18 16 0 6 5 10 11 10 3 0 5-1 7-1s4 1 7 1c6 0 11-4 11-10 0-8-8-16-18-16z"/></svg></span>
        </div>
        <h4 class="fw-bold text-dark mb-2">Matching You With Companions...</h4>
        <p class="text-muted small mb-3" id="recLoadingStatus">Analyzing your 7 lifestyle preferences...</p>
        <div class="progress rec-progress-track mx-auto" style="max-width: 280px;">
            <div class="progress-bar rec-loading-bar" id="recLoadingBar" style="width: 25%;"></div>
        </div>
    </div>
</div>

<!-- Wishlist Modal -->
<div class="modal fade" id="wishlistModal" tabindex="-1" aria-labelledby="wishlistModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-lg">
        <div class="modal-content border-0 shadow-lg" style="border-radius: var(--paw-radius-lg);">
            <div class="modal-header border-bottom bg-light">
                <h5 class="modal-title fw-bold" id="wishlistModalLabel">
                    <i class="bi bi-heart-fill text-danger me-2"></i> Your Saved Companion Wishlist
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body p-4" id="wishlistModalBody" data-context-path="${pageContext.request.contextPath}">
                <c:choose>
                    <c:when test="${empty wishlistPets}">
                        <div class="text-center py-4 text-muted">
                            <i class="bi bi-heart fs-1 text-danger opacity-50"></i>
                            <p class="mt-2 mb-0 small">Your wishlist is empty. Click "Add to Wishlist" on any recommended pet to save them here.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="list-group list-group-flush">
                            <c:forEach var="wp" items="${wishlistPets}">
                                <div class="list-group-item d-flex flex-wrap align-items-center justify-content-between gap-3 px-0 py-3">
                                    <div class="d-flex align-items-center gap-3">
                                        <span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill">${wp.type}</span>
                                        <div>
                                            <div class="fw-bold text-dark"><c:out value="${wp.name}" /></div>
                                            <div class="small text-muted"><c:out value="${wp.breed}" /> &bull; ${wp.age} ${wp.age == 1 ? 'yr' : 'yrs'}</div>
                                        </div>
                                    </div>
                                    <div class="d-flex gap-2">
                                        <a href="${pageContext.request.contextPath}/pets/details?id=${wp.id}" class="btn btn-sm btn-outline-secondary">View Details</a>
                                        <a href="${pageContext.request.contextPath}/applications/apply?petId=${wp.id}" class="btn btn-sm btn-paw-secondary">Adopt Now</a>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
