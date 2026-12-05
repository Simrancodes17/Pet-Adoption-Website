<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Your Top Companion Matches | Find Your Perfect Companion" />
<jsp:include page="/WEB-INF/jsp/common/header.jsp" />
<jsp:include page="/WEB-INF/jsp/common/navbar.jsp" />
<jsp:include page="/WEB-INF/jsp/common/alerts.jsp" />

<!-- Results Hero Banner -->
<section class="rec-hero-section rec-results-hero position-relative overflow-hidden">
    <div class="rec-paw-decorations" aria-hidden="true">
        <span class="rec-paw rec-paw-1"><svg viewBox="0 0 64 64" width="36" height="36" fill="currentColor"><circle cx="16" cy="20" r="6"/><circle cx="28" cy="13" r="6"/><circle cx="40" cy="14" r="6"/><circle cx="50" cy="22" r="6"/><path d="M32 26c-10 0-18 8-18 16 0 6 5 10 11 10 3 0 5-1 7-1s4 1 7 1c6 0 11-4 11-10 0-8-8-16-18-16z"/></svg></span>
        <span class="rec-paw rec-paw-2"><i class="bi bi-heart-fill"></i></span>
        <span class="rec-paw rec-paw-4"><svg viewBox="0 0 64 64" width="38" height="38" fill="currentColor"><circle cx="16" cy="20" r="6"/><circle cx="28" cy="13" r="6"/><circle cx="40" cy="14" r="6"/><circle cx="50" cy="22" r="6"/><path d="M32 26c-10 0-18 8-18 16 0 6 5 10 11 10 3 0 5-1 7-1s4 1 7 1c6 0 11-4 11-10 0-8-8-16-18-16z"/></svg></span>
        <span class="rec-paw rec-paw-5"><i class="bi bi-stars"></i></span>
    </div>

    <div class="container position-relative" style="z-index: 2;">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div>
                <div class="rec-pastel-pill mb-2">
                    <i class="bi bi-stars"></i> Find Your Perfect Companion &bull; AI Match Results
                </div>
                <h1 class="rec-hero-title mb-1" style="font-size: 2.25rem;">
                    Your Top <span>Recommended Pets</span>
                </h1>
                <p class="text-muted small mb-0">
                    Ranked from highest to lowest compatibility across all available shelter companions.
                    <c:if test="${preferencesSavedToAccount}">
                        <span class="badge bg-success-subtle text-success border border-success-subtle ms-2">
                            <i class="bi bi-check-circle-fill me-1"></i> Preferences Saved
                        </span>
                    </c:if>
                </p>
            </div>

            <div class="d-flex flex-wrap gap-2">
                <a href="${pageContext.request.contextPath}/recommendations" class="btn btn-paw-outline btn-sm px-3 py-2">
                    <i class="bi bi-sliders me-1"></i> Adjust Preferences
                </a>
                <button type="button" class="btn btn-sm rec-wishlist-pill-btn px-3 py-2" data-bs-toggle="modal" data-bs-target="#wishlistModal">
                    <i class="bi bi-heart-fill text-danger me-1"></i>
                    Wishlist (<span id="globalWishlistCount">${not empty wishlistIds ? wishlistIds.size() : 0}</span>)
                </button>
            </div>
        </div>

        <!-- Selected Preferences Summary Strip -->
        <div class="rec-pref-summary-bar">
            <span class="small fw-bold text-muted me-1"><i class="bi bi-person-check-fill text-success me-1"></i> Your Profile:</span>
            <span class="rec-pref-chip"><strong>Type:</strong> <c:out value="${preference.petType}" /></span>
            <span class="rec-pref-chip"><strong>Home:</strong> <c:out value="${preference.livingArrangement}" /></span>
            <span class="rec-pref-chip"><strong>Time:</strong> <c:out value="${preference.availableTime}" /></span>
            <span class="rec-pref-chip"><strong>Size:</strong> <c:out value="${preference.petSize}" /></span>
            <span class="rec-pref-chip"><strong>Experience:</strong> <c:out value="${preference.experience}" /></span>
            <span class="rec-pref-chip"><strong>Activity:</strong> <c:out value="${preference.activityLevel}" /></span>
            <span class="rec-pref-chip"><strong>Age:</strong> <c:out value="${preference.petAge}" /></span>
        </div>
    </div>
</section>

<!-- Recommendations Grid -->
<section class="container my-5" id="recResultsSection" data-context-path="${pageContext.request.contextPath}">
    <c:choose>
        <c:when test="${empty recommendations}">
            <div class="card card-paw p-5 text-center border-0 shadow-sm mx-auto" style="max-width: 640px;">
                <div class="mb-3 display-4 text-muted"><i class="bi bi-search-heart"></i></div>
                <h3 class="fw-bold mb-2">No Available Companions Right Now</h3>
                <p class="text-muted small mb-4">
                    All shelter pets are currently adopted or pending review. Check back soon or browse our full pet directory and breed guides.
                </p>
                <div class="d-flex justify-content-center gap-2">
                    <a href="${pageContext.request.contextPath}/recommendations" class="btn btn-paw-outline btn-sm">
                        <i class="bi bi-arrow-left me-1"></i> Back to Questionnaire
                    </a>
                    <a href="${pageContext.request.contextPath}/search" class="btn btn-paw-primary btn-sm">
                        <i class="bi bi-search me-1"></i> Browse All Pets
                    </a>
                </div>
            </div>
        </c:when>

        <c:otherwise>
            <div class="row g-4">
                <c:forEach var="rec" items="${recommendations}" varStatus="status">
                    <c:set var="pet" value="${rec.pet}" />
                    <c:set var="isWishlisted" value="${not empty wishlistIds and wishlistIds.contains(pet.id)}" />

                    <div class="${status.index == 0 ? 'col-12' : 'col-lg-6'}">
                        <article class="rec-result-card ${status.index == 0 ? 'rec-top-match-card' : ''} scroll-reveal">
                            <div class="row g-0 h-100">
                                <!-- Pet Image Column -->
                                <div class="${status.index == 0 ? 'col-lg-5' : 'col-md-5'}">
                                    <div class="rec-card-media-wrap h-100">
                                        <c:choose>
                                            <c:when test="${pet.photoPath.startsWith('http')}">
                                                <img src="${pet.photoPath}" class="rec-card-img pet-card-img" alt="${pet.name}" data-species="${pet.type}">
                                            </c:when>
                                            <c:otherwise>
                                                <c:set var="recFbUrl" value="https://images.unsplash.com/photo-1543466835-00a7907e9de1?auto=format&fit=crop&w=600&q=80" />
                                                <c:if test="${pet.type == 'Cat'}"><c:set var="recFbUrl" value="https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=600&q=80" /></c:if>
                                                <c:if test="${pet.type == 'Rabbit'}"><c:set var="recFbUrl" value="https://images.unsplash.com/photo-1585110396000-c9ffd4e4b308?auto=format&fit=crop&w=600&q=80" /></c:if>
                                                <c:if test="${pet.type == 'Bird'}"><c:set var="recFbUrl" value="https://images.unsplash.com/photo-1552728089-57bdde30beb3?auto=format&fit=crop&w=600&q=80" /></c:if>
                                                <c:if test="${pet.type == 'Hamster'}"><c:set var="recFbUrl" value="https://images.unsplash.com/photo-1425082661705-1834bfd09dca?auto=format&fit=crop&w=600&q=80" /></c:if>
                                                <c:if test="${pet.type == 'Turtle'}"><c:set var="recFbUrl" value="https://images.unsplash.com/photo-1508455858334-95337ba25607?auto=format&fit=crop&w=600&q=80" /></c:if>
                                                <img src="${recFbUrl}" class="rec-card-img pet-card-img" alt="${pet.name}" data-species="${pet.type}">
                                            </c:otherwise>
                                        </c:choose>

                                        <span class="rec-rank-badge ${status.index == 0 ? 'rec-rank-first' : ''}">
                                            <c:choose>
                                                <c:when test="${status.index == 0}">
                                                    <i class="bi bi-trophy-fill me-1"></i> #1 Best Match
                                                </c:when>
                                                <c:otherwise>
                                                    #${status.index + 1} Match
                                                </c:otherwise>
                                            </c:choose>
                                        </span>

                                        <span class="rec-species-pill">
                                            <c:out value="${pet.type}" />
                                        </span>
                                    </div>
                                </div>

                                <!-- Pet Details & Score Column -->
                                <div class="${status.index == 0 ? 'col-lg-7' : 'col-md-7'} d-flex flex-column">
                                    <div class="rec-card-body d-flex flex-column h-100">
                                        <!-- Header: Name + Compatibility Gauge -->
                                        <div class="d-flex justify-content-between align-items-start gap-3 mb-3">
                                            <div>
                                                <div class="d-flex align-items-center gap-2 flex-wrap mb-1">
                                                    <h3 class="rec-pet-name mb-0"><c:out value="${pet.name}" /></h3>
                                                    <span class="badge badge-available rounded-pill px-2 py-1" style="font-size: 0.7rem;">
                                                        <i class="bi bi-check-circle-fill me-1"></i> <c:out value="${pet.adoptionStatus}" />
                                                    </span>
                                                </div>
                                                <div class="text-muted small">
                                                    <strong class="text-dark"><c:out value="${pet.breed}" /></strong>
                                                    &bull; ${pet.age} ${pet.age == 1 ? 'Year' : 'Years'} Old
                                                    <c:if test="${not empty pet.location}">
                                                        &bull; <i class="bi bi-geo-alt-fill text-danger"></i> <c:out value="${pet.location}" />
                                                    </c:if>
                                                </div>
                                            </div>

                                            <!-- Compatibility Percentage Gauge -->
                                            <div class="rec-score-ring-wrap" title="Compatibility Score: ${rec.compatibilityPercentage}">
                                                <div class="rec-score-ring" style="--score-pct: ${rec.compatibilityScore};">
                                                    <div class="rec-score-inner">
                                                        <span class="rec-score-value">${rec.compatibilityPercentage}</span>
                                                        <span class="rec-score-caption">Match</span>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>

                                        <!-- Pet Traits Pills: Size, Personality, Activity -->
                                        <div class="rec-traits-grid mb-3">
                                            <div class="rec-trait-box">
                                                <span class="rec-trait-label"><i class="bi bi-arrows-angle-expand me-1"></i> Size</span>
                                                <span class="rec-trait-value"><c:out value="${rec.size}" /></span>
                                            </div>
                                            <div class="rec-trait-box">
                                                <span class="rec-trait-label"><i class="bi bi-lightning-charge me-1"></i> Energy</span>
                                                <span class="rec-trait-value"><c:out value="${rec.activityLevel}" /></span>
                                            </div>
                                            <div class="rec-trait-box rec-trait-personality">
                                                <span class="rec-trait-label"><i class="bi bi-emoji-smile me-1"></i> Personality</span>
                                                <span class="rec-trait-value"><c:out value="${rec.personality}" /></span>
                                            </div>
                                        </div>

                                        <!-- Match Explanation Box -->
                                        <div class="rec-reason-box mb-3">
                                            <div class="rec-reason-title">
                                                <i class="bi bi-stars text-success me-1"></i> Why <c:out value="${pet.name}" /> matches you
                                            </div>
                                            <p class="rec-reason-text mb-0">
                                                <c:out value="${rec.matchReason}" />
                                            </p>
                                        </div>

                                        <!-- Score Breakdown Bar (7-factor transparency) -->
                                        <div class="mb-3">
                                            <button class="btn btn-link btn-sm p-0 text-decoration-none text-muted fw-semibold"
                                                    type="button" data-bs-toggle="collapse" data-bs-target="#breakdown-${pet.id}" aria-expanded="false">
                                                <i class="bi bi-bar-chart-fill me-1"></i> View 7-Factor Score Breakdown
                                            </button>
                                            <div class="collapse mt-2" id="breakdown-${pet.id}">
                                                <div class="rec-breakdown-panel">
                                                    <span>Type: <strong>${rec.scoreBreakdown['petType']}/30</strong></span>
                                                    <span>Home: <strong>${rec.scoreBreakdown['livingArrangement']}/15</strong></span>
                                                    <span>Time: <strong>${rec.scoreBreakdown['availableTime']}/15</strong></span>
                                                    <span>Size: <strong>${rec.scoreBreakdown['petSize']}/15</strong></span>
                                                    <span>Experience: <strong>${rec.scoreBreakdown['experience']}/10</strong></span>
                                                    <span>Activity: <strong>${rec.scoreBreakdown['activityLevel']}/10</strong></span>
                                                    <span>Age: <strong>${rec.scoreBreakdown['petAge']}/5</strong></span>
                                                </div>
                                            </div>
                                        </div>

                                        <!-- Card Action Buttons -->
                                        <div class="rec-card-actions mt-auto pt-3 border-top d-flex flex-wrap gap-2">
                                            <a href="${pageContext.request.contextPath}/pets/details?id=${pet.id}"
                                               class="btn btn-outline-secondary btn-sm flex-fill">
                                                <i class="bi bi-eye me-1"></i> View Details
                                            </a>

                                            <button type="button"
                                                    class="btn btn-sm flex-fill rec-wishlist-btn ${isWishlisted ? 'is-wishlisted' : ''}"
                                                    data-pet-id="${pet.id}"
                                                    data-pet-name="<c:out value='${pet.name}' />"
                                                    onclick="toggleRecommendationWishlist(this)">
                                                <i class="bi ${isWishlisted ? 'bi-heart-fill text-danger' : 'bi-heart'} me-1"></i>
                                                <span class="wishlist-btn-label">${isWishlisted ? 'In Wishlist' : 'Add to Wishlist'}</span>
                                            </button>

                                            <a href="${pageContext.request.contextPath}/applications/apply?petId=${pet.id}"
                                               class="btn btn-paw-secondary btn-adopt-cta btn-sm flex-fill fw-bold">
                                                <i class="bi bi-heart-pulse-fill me-1"></i> Adopt Now
                                            </a>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </article>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>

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

<!-- Wishlist Toast Notification -->
<div class="position-fixed bottom-0 end-0 p-3" style="z-index: 1100;">
    <div id="recWishlistToast" class="toast align-items-center text-white bg-dark border-0" role="alert" aria-live="assertive" aria-atomic="true">
        <div class="d-flex">
            <div class="toast-body" id="recWishlistToastMsg">Updated your wishlist!</div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/common/footer.jsp" />
