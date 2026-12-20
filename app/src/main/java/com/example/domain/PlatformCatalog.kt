package com.example.domain

import android.net.Uri

object PlatformCatalog {

  private fun googleSiteQuery(site: String, p: PublicSearchParams, includeEmail: Boolean = false): String {
    val parts = buildList {
      add("site:$site")
      if (p.handle.isNotBlank()) add("\"${p.handle.removePrefix("@").trim()}\"")
      if (p.fullName.isNotBlank()) add("\"${p.fullName.trim()}\"")
      if (includeEmail && p.email.isNotBlank()) add("\"${p.email.trim()}\"")
      if (p.city.isNotBlank()) add("\"${p.city.trim()}\"")
      if (p.country.isNotBlank()) add("\"${p.country.trim()}\"")
    }
    val q = if (parts.size > 1) parts.joinToString(" ") else "site:$site"
    return "https://www.google.com/search?q=${Uri.encode(q)}"
  }

  private fun govDomainForCountry(country: String): String {
    val normalized = country.trim().lowercase()
    return when {
      normalized in listOf("uk", "united kingdom", "britain", "england", "scotland", "wales") -> ".gov.uk"
      normalized in listOf("canada", "ca") -> ".gc.ca"
      normalized in listOf("australia", "au") -> ".gov.au"
      normalized in listOf("india", "in") -> ".gov.in"
      normalized in listOf("germany", "de") -> ".bund.de"
      normalized in listOf("france", "fr") -> ".gouv.fr"
      normalized in listOf("ireland", "ie") -> ".gov.ie"
      normalized in listOf("new zealand", "nz") -> ".govt.nz"
      else -> ".gov"
    }
  }

  val platforms: List<PlatformMeta> = listOf(
    PlatformMeta(
      id = "instagram",
      name = "Instagram",
      category = PlatformCategory.SOCIAL,
      tagline = "Posts, reels, tagged photos & bio matches",
      supportsPhotoHandoff = false,
      apiNote = "Meta blocks automated third-party face scraping across profiles.",
      homeUrl = "https://www.instagram.com/",
      removalUrl = "https://help.instagram.com/contact/1652567838289083",
      queryBuilder = { p ->
        if (p.handle.isNotBlank() && p.fullName.isBlank()) {
          "https://www.instagram.com/${Uri.encode(p.handle.removePrefix("@").trim())}/"
        } else {
          googleSiteQuery("instagram.com", p)
        }
      },
      removalSteps = listOf(
        "Copy the exact profile or post URL containing your photo.",
        "Open Instagram's Impersonation or Privacy Report form.",
        "Verify your identity if requested and submit the report.",
        "Switch your own account to Private and disable auto-tagging under Settings > Privacy.",
      ),
    ),
    PlatformMeta(
      id = "tiktok",
      name = "TikTok",
      category = PlatformCategory.SOCIAL,
      tagline = "Creator videos, comments & @handle search",
      supportsPhotoHandoff = false,
      apiNote = "TikTok does not offer a public reverse-face lookup API.",
      homeUrl = "https://www.tiktok.com/",
      removalUrl = "https://www.tiktok.com/legal/report/privacy",
      queryBuilder = { p ->
        if (p.handle.isNotBlank() && p.fullName.isBlank()) {
          "https://www.tiktok.com/@${Uri.encode(p.handle.removePrefix("@").trim())}"
        } else {
          googleSiteQuery("tiktok.com", p)
        }
      },
      removalSteps = listOf(
        "Open the TikTok video or account showing your face or personal info.",
        "Submit TikTok's Privacy Violation Report using the video URL.",
        "In your own TikTok settings, turn off 'Suggest your account to others' and downloads.",
      ),
    ),
    PlatformMeta(
      id = "facebook",
      name = "Facebook",
      category = PlatformCategory.SOCIAL,
      tagline = "Public profiles, albums & tagged mentions",
      supportsPhotoHandoff = false,
      apiNote = "Meta restricts external automated facial indexing of Facebook users.",
      homeUrl = "https://www.facebook.com/",
      removalUrl = "https://www.facebook.com/help/contact/144059062408922",
      queryBuilder = { p -> googleSiteQuery("facebook.com", p) },
      removalSteps = listOf(
        "Copy the URL of the unauthorized photo or impersonating profile.",
        "Submit Facebook's Photo Privacy / Impersonation report form.",
        "Enable 'Review posts you're tagged in' and lock down public search indexing.",
      ),
    ),
    PlatformMeta(
      id = "x",
      name = "X (Twitter)",
      category = PlatformCategory.SOCIAL,
      tagline = "Public posts, replies & profile avatars",
      supportsPhotoHandoff = false,
      apiNote = "X prohibits automated biometric scraping without user consent.",
      homeUrl = "https://x.com/",
      removalUrl = "https://help.x.com/en/forms/safety-and-sensitive-content/private-information",
      queryBuilder = { p ->
        val terms = listOfNotNull(
          p.handle.takeIf { it.isNotBlank() }?.removePrefix("@"),
          p.fullName.takeIf { it.isNotBlank() },
          p.city.takeIf { it.isNotBlank() },
        ).joinToString(" ")
        if (terms.isNotBlank()) {
          "https://x.com/search?q=${Uri.encode(terms)}&f=user"
        } else {
          googleSiteQuery("x.com", p)
        }
      },
      removalSteps = listOf(
        "Save the post URL and screenshot before reporting.",
        "Use X's Private Information or Non-Consensual Media form.",
        "Turn off 'Let others find you by email/phone' in Privacy & Safety.",
      ),
    ),
    PlatformMeta(
      id = "linkedin",
      name = "LinkedIn",
      category = PlatformCategory.SOCIAL,
      tagline = "Headshots, job history & public profiles",
      supportsPhotoHandoff = false,
      apiNote = "LinkedIn strictly enforces anti-scraping rules on member photos.",
      homeUrl = "https://www.linkedin.com/",
      removalUrl = "https://www.linkedin.com/help/linkedin/answer/a1340548",
      queryBuilder = { p -> googleSiteQuery("linkedin.com/in", p) },
      removalSteps = listOf(
        "Search your name and employer to find cached or duplicate headshots.",
        "In Settings > Visibility, restrict profile photo visibility to '1st-degree connections'.",
        "Report fake profiles via LinkedIn's Impersonation form.",
      ),
    ),
    PlatformMeta(
      id = "youtube",
      name = "YouTube",
      category = PlatformCategory.SOCIAL,
      tagline = "Thumbnails, shorts, streams & channel names",
      supportsPhotoHandoff = false,
      apiNote = "YouTube offers privacy complaints for identifiable faces in videos.",
      homeUrl = "https://www.youtube.com/",
      removalUrl = "https://support.google.com/youtube/answer/2801895",
      queryBuilder = { p ->
        val terms = listOfNotNull(
          p.fullName.takeIf { it.isNotBlank() },
          p.handle.takeIf { it.isNotBlank() }?.removePrefix("@"),
          p.city.takeIf { it.isNotBlank() },
        ).joinToString(" ")
        if (terms.isNotBlank()) {
          "https://www.youtube.com/results?search_query=${Uri.encode(terms)}"
        } else {
          googleSiteQuery("youtube.com", p)
        }
      },
      removalSteps = listOf(
        "Note the exact video URL and timestamp where your face appears.",
        "File YouTube's Privacy Complaint Process (48-hour uploader blur window).",
        "Confirm whether voice or personal info is also audible or visible.",
      ),
    ),
    PlatformMeta(
      id = "reddit",
      name = "Reddit",
      category = PlatformCategory.SOCIAL,
      tagline = "Public threads, photo posts & username history",
      supportsPhotoHandoff = false,
      apiNote = "Reddit enforces strict rules against doxxing and personal info.",
      homeUrl = "https://www.reddit.com/",
      removalUrl = "https://www.reddit.com/report",
      queryBuilder = { p -> googleSiteQuery("reddit.com", p, includeEmail = true) },
      removalSteps = listOf(
        "Select 'Sharing personal information' in Reddit's report menu.",
        "Paste the thread or comment permalink directly.",
        "Check archived search results in Google after deletion.",
      ),
    ),
    PlatformMeta(
      id = "github",
      name = "GitHub",
      category = PlatformCategory.SOCIAL,
      tagline = "Developer avatars, commits & public email exposure",
      supportsPhotoHandoff = false,
      apiNote = "Public git commits and avatars are indexed by search engines.",
      homeUrl = "https://github.com/",
      removalUrl = "https://support.github.com/contact/privacy",
      queryBuilder = { p -> googleSiteQuery("github.com", p, includeEmail = true) },
      removalSteps = listOf(
        "Enable GitHub's 'Keep my email addresses private' setting.",
        "Remove any personal avatar you no longer want indexed publicly.",
      ),
    ),
    // Visual & Face Search Engines
    PlatformMeta(
      id = "google_lens",
      name = "Google Lens",
      category = PlatformCategory.REVERSE_IMAGE,
      tagline = "Reverse-search your cropped face across the public web",
      supportsPhotoHandoff = true,
      apiNote = "Share your cropped face directly or upload via Google Lens.",
      homeUrl = "https://lens.google.com/",
      removalUrl = "https://myactivity.google.com/results-about-you",
      queryBuilder = { p ->
        val q = listOfNotNull(
          p.fullName.takeIf { it.isNotBlank() }?.let { "\"$it\"" },
          p.email.takeIf { it.isNotBlank() }?.let { "\"$it\"" },
          p.city.takeIf { it.isNotBlank() },
          p.country.takeIf { it.isNotBlank() },
        ).joinToString(" ")
        if (q.isNotBlank()) "https://www.google.com/search?q=${Uri.encode(q)}" else "https://lens.google.com/"
      },
      removalSteps = listOf(
        "Open Google 'Results about you' to track personal contact info.",
        "Submit removal requests for pages showing phone, email, or address.",
        "Use the Outdated Content tool once a host deletes your photo.",
      ),
    ),
    PlatformMeta(
      id = "bing_visual",
      name = "Bing Visual Search",
      category = PlatformCategory.REVERSE_IMAGE,
      tagline = "Cross-web visual match index & cached thumbnails",
      supportsPhotoHandoff = true,
      apiNote = "Upload your prepared face crop directly on Bing Visual Search.",
      homeUrl = "https://www.bing.com/visualsearch",
      removalUrl = "https://www.bing.com/webmasters/tools/content-removal",
      queryBuilder = { p ->
        val q = listOfNotNull(
          p.fullName.takeIf { it.isNotBlank() }?.let { "\"$it\"" },
          p.handle.takeIf { it.isNotBlank() }?.removePrefix("@"),
        ).joinToString(" ")
        if (q.isNotBlank()) "https://www.bing.com/images/search?q=${Uri.encode(q)}" else "https://www.bing.com/visualsearch"
      },
      removalSteps = listOf(
        "Upload your face crop on Bing Visual Search to inspect indexed matches.",
        "Request cache removal using Bing's Content Removal Tool once the source page is removed.",
      ),
    ),
    PlatformMeta(
      id = "tineye",
      name = "TinEye",
      category = PlatformCategory.REVERSE_IMAGE,
      tagline = "Exact & modified photo copy tracker across news & blogs",
      supportsPhotoHandoff = true,
      apiNote = "Upload your face crop on TinEye to trace exact repost locations.",
      homeUrl = "https://tineye.com/",
      removalUrl = "https://tineye.com/contact",
      queryBuilder = { _ -> "https://tineye.com/" },
      removalSteps = listOf(
        "TinEye indexes exact image copies and crops across public sites.",
        "Remove the image at the original source domain; TinEye updates automatically on recrawl.",
      ),
    ),
    PlatformMeta(
      id = "yandex_images",
      name = "Yandex Images",
      category = PlatformCategory.REVERSE_IMAGE,
      tagline = "Alternative global reverse-image crawler",
      supportsPhotoHandoff = true,
      apiNote = "Upload only if you choose; independent web index with broad coverage.",
      homeUrl = "https://yandex.com/images/",
      removalUrl = "https://yandex.com/support/search/troubleshooting/del-site.html",
      queryBuilder = { p ->
        if (p.fullName.isNotBlank()) {
          "https://yandex.com/images/search?text=${Uri.encode(p.fullName)}"
        } else {
          "https://yandex.com/images/"
        }
      },
      removalSteps = listOf(
        "Use Yandex's camera icon to check whether older copies remain indexed globally.",
        "Request deletion of outdated links once removed from the host site.",
      ),
    ),
    // Public & Government Information (Independent directory — not affiliated)
    PlatformMeta(
      id = "gov_web_index",
      name = "Public .gov Web Check",
      category = PlatformCategory.PUBLIC_RECORDS,
      tagline = "Search publicly indexed government pages for your name & location",
      supportsPhotoHandoff = false,
      apiNote = "Independent web search only. Does not access private government or police databases.",
      homeUrl = "https://www.usa.gov/",
      removalUrl = "https://myactivity.google.com/results-about-you",
      queryBuilder = { p ->
        val domain = govDomainForCountry(p.country)
        val parts = buildList {
          add("site:$domain")
          if (p.fullName.isNotBlank()) add("\"${p.fullName.trim()}\"")
          if (p.city.isNotBlank()) add("\"${p.city.trim()}\"")
          if (p.birthDate.isNotBlank()) add("\"${p.birthDate.trim()}\"")
        }
        val q = if (parts.size > 1) parts.joinToString(" ") else "site:$domain public records"
        "https://www.google.com/search?q=${Uri.encode(q)}"
      },
      removalSteps = listOf(
        "Review whether any public agency page displays personal details you want checked.",
        "Contact the publishing agency directly for correction or redaction rules.",
        "Use Google 'Results about you' to request de-indexing if sensitive contact info appears.",
      ),
    ),
    PlatformMeta(
      id = "foia_gov",
      name = "FOIA.gov Portal",
      category = PlatformCategory.PUBLIC_RECORDS,
      tagline = "Official U.S. Freedom of Information Act agency lookup",
      supportsPhotoHandoff = false,
      apiNote = "Independent link to foia.gov. Not affiliated with the U.S. Department of Justice.",
      homeUrl = "https://www.foia.gov/",
      removalUrl = "https://www.foia.gov/",
      queryBuilder = { _ -> "https://www.foia.gov/" },
      removalSteps = listOf(
        "Use the official FOIA.gov directory to locate the right federal agency.",
        "Review whether the records are already posted publicly before filing.",
        "Submit Privacy Act / FOIA requests only through the official agency portal.",
      ),
    ),
    PlatformMeta(
      id = "fbi_record_info",
      name = "FBI Record Check Info",
      category = PlatformCategory.PUBLIC_RECORDS,
      tagline = "Official guide to requesting your own Identity History Summary",
      supportsPhotoHandoff = false,
      apiNote = "Independent info link only. Restricted law enforcement databases cannot be searched by this app.",
      homeUrl = "https://www.fbi.gov/how-we-can-help-you/more-fbi-services-and-information/rap-sheets-identity-history-summary-checks",
      removalUrl = "https://www.fbi.gov/how-we-can-help-you/more-fbi-services-and-information/rap-sheets-identity-history-summary-checks",
      queryBuilder = { _ ->
        "https://www.fbi.gov/how-we-can-help-you/more-fbi-services-and-information/rap-sheets-identity-history-summary-checks"
      },
      removalSteps = listOf(
        "Only individuals can request their own official Identity History Summary directly from the FBI.",
        "Check the official FBI instructions for approved submission and fingerprint steps.",
        "If an entry is inaccurate, follow the FBI challenge process listed on fbi.gov.",
      ),
    ),
    PlatformMeta(
      id = "usagov_vital",
      name = "USA.gov Vital Records",
      category = PlatformCategory.PUBLIC_RECORDS,
      tagline = "Official state directory for birth, marriage & public records",
      supportsPhotoHandoff = false,
      apiNote = "Independent directory link to usa.gov. Not affiliated with any government agency.",
      homeUrl = "https://www.usa.gov/vital-records",
      removalUrl = "https://www.usa.gov/state-local-governments",
      queryBuilder = { _ -> "https://www.usa.gov/vital-records" },
      removalSteps = listOf(
        "Birth, marriage, and local records are maintained by state or county agencies, not federally.",
        "Use USA.gov to verify you are visiting an official .gov agency before sharing personal info.",
        "Avoid third-party resellers that charge extra fees for official records.",
      ),
    ),
    PlatformMeta(
      id = "namus_public",
      name = "NamUs Public Directory",
      category = PlatformCategory.PUBLIC_RECORDS,
      tagline = "Public missing & unidentified persons information system",
      supportsPhotoHandoff = false,
      apiNote = "Independent link to namus.nij.ojp.gov. Publicly accessible resource; not affiliated.",
      homeUrl = "https://namus.nij.ojp.gov/",
      removalUrl = "https://namus.nij.ojp.gov/",
      queryBuilder = { _ -> "https://namus.nij.ojp.gov/" },
      removalSteps = listOf(
        "Use the official NamUs dashboards directly in your browser to search public cases.",
        "Contact local law enforcement directly if you have information about a missing person.",
        "Keep personal contact details private when checking public case records.",
      ),
    ),
    PlatformMeta(
      id = "ic3_report",
      name = "IC3 & IdentityTheft.gov",
      category = PlatformCategory.PUBLIC_RECORDS,
      tagline = "Official cybercrime, impersonation & identity theft reporting",
      supportsPhotoHandoff = false,
      apiNote = "Independent links to official reporting sites. MirrorCheck never files reports on your behalf.",
      homeUrl = "https://www.ic3.gov/",
      removalUrl = "https://www.identitytheft.gov/",
      queryBuilder = { _ -> "https://www.ic3.gov/" },
      removalSteps = listOf(
        "Document impersonation URLs, usernames, timestamps, and screenshots locally.",
        "Submit cybercrime or fraud reports directly on ic3.gov.",
        "Use identitytheft.gov for a guided personal recovery checklist.",
      ),
    ),
  )

  val removalGuides: List<RemovalGuide> = listOf(
    RemovalGuide(
      id = "google_results_about_you",
      title = "Google: Remove Personal Info",
      category = "Search Engines",
      summary = "Monitor and request removal of phone numbers, home addresses, emails, and unauthorized personal images.",
      officialUrl = "https://myactivity.google.com/results-about-you",
      steps = listOf(
        "Open Google 'Results about you' while signed into your Google account.",
        "Add your legal name, phone numbers, email addresses, and home address.",
        "Enable alerts so Google notifies you if new pages list your details.",
        "Submit direct removal requests for non-consensual explicit or sensitive images.",
      ),
    ),
    RemovalGuide(
      id = "gov_records_rights",
      title = "Request or Correct Official Records",
      category = "Public & Gov. Info",
      summary = "Understand how to review records federal or state agencies hold about you using official FOIA and Privacy Act portals.",
      officialUrl = "https://www.foia.gov/",
      steps = listOf(
        "Confirm which agency holds the record (federal via foia.gov, vital/local via usa.gov/state-local-governments).",
        "Never upload ID scans to unverified third-party lookup sites — use .gov portals only.",
        "For personal federal history checks or error challenges, follow the official instructions on fbi.gov.",
      ),
    ),
    RemovalGuide(
      id = "identity_theft_recovery",
      title = "Impersonation & Identity Recovery",
      category = "Public & Gov. Info",
      summary = "Official steps if someone uses your name, birthday, city, or photos to impersonate you online.",
      officialUrl = "https://www.identitytheft.gov/",
      steps = listOf(
        "Save screenshots and URLs of the impersonating profile or exposed data.",
        "File a recovery plan directly on identitytheft.gov and report online fraud to ic3.gov.",
        "Submit platform takedown reports using the official links in the Platforms tab.",
      ),
    ),
    RemovalGuide(
      id = "pimeyes_optout",
      title = "PimEyes Face Index Opt-Out",
      category = "Face Databases",
      summary = "Request removal of your face from PimEyes public facial search results.",
      officialUrl = "https://pimeyes.com/en/opt-out-request-form",
      steps = listOf(
        "Open the official PimEyes Opt-Out Request Form.",
        "Submit a clear reference photo or URL of the indexed result (used only to block future indexing).",
        "Confirm your email to finalize the opt-out request.",
      ),
    ),
    RemovalGuide(
      id = "facecheck_removal",
      title = "FaceCheck.ID Takedown Request",
      category = "Face Databases",
      summary = "Opt your face and associated profile links out of FaceCheck search results.",
      officialUrl = "https://facecheck.id/Face-Search/RemoveMyPhotos",
      steps = listOf(
        "Visit the official FaceCheck photo removal page.",
        "Provide the result IDs or profile URLs you want removed.",
        "Verify ownership and save your confirmation reference.",
      ),
    ),
    RemovalGuide(
      id = "social_lockdown",
      title = "Lock Down Face Tagging Everywhere",
      category = "Prevention",
      summary = "Stop future photos from linking your face to your name across Meta, TikTok, and LinkedIn.",
      officialUrl = "https://ssd.eff.org/",
      steps = listOf(
        "Disable auto-tagging and require manual tag approval on Instagram & Facebook.",
        "Set profile discovery by email/phone to 'Off' on X, TikTok, and LinkedIn.",
        "Always strip EXIF GPS metadata with MirrorCheck before sharing photos publicly.",
      ),
    ),
  )

  val hygieneChecklist: List<HygieneItem> = listOf(
    HygieneItem("exif_strip", "Strip GPS & camera EXIF before posting", "Use 'Save Safe Copy' in Scan after selecting any photo."),
    HygieneItem("tag_approval", "Enable manual tag review on social apps", "Prevents friends' uploads from publicly linking your face."),
    HygieneItem("google_alerts", "Activate Google 'Results about you'", "Get notified when your name, email, or phone appears online."),
    HygieneItem("reverse_sweep", "Run quarterly visual search checks", "Check Google Lens, Bing, and TinEye using a fresh cropped portrait."),
    HygieneItem("email_privacy", "Hide email & phone from profile lookup", "Stops people from resolving accounts from contact leaks."),
    HygieneItem("broker_optout", "Opt out of facial search aggregators", "Submit official opt-outs to PimEyes and FaceCheck.ID."),
    HygieneItem("gov_domain_verify", "Verify .gov domains before sharing ID info", "Never pay third-party sites claiming instant police database access."),
  )

  fun findById(id: String): PlatformMeta? = platforms.firstOrNull { it.id == id }
}
