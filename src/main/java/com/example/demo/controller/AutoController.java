package com.example.demo.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
// ADDED IMPORTS FOR BILL FUNCTIONALITY
import org.springframework.http.HttpHeaders; 
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType; 

// <--- EVENT MANAGEMENT ADDITION --->
import com.example.demo.model.dto.EventSummaryDTO; 
import com.example.demo.service.EventService;
// <--- END EVENT MANAGEMENT ADDITION --->

import com.example.demo.model.*;
import com.example.demo.model.dto.MaintenanceBillRequest;
import com.example.demo.model.exception.PdfGenerationException;
import com.example.demo.model.exception.ResourceNotFoundException;
import com.example.demo.repository.*;
import com.example.demo.service.UserService;
import com.example.demo.service.NotificationService;
// --- NEW BILL IMPORTS ---
import com.example.demo.service.MaintenanceBillService;



// Standard Imports
import java.io.ByteArrayOutputStream; 
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.io.IOException;
import java.time.LocalDate; 
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;
import java.time.format.DateTimeFormatter; 

@Controller
@RequestMapping("/") // Base mapping for all handlers in this controller
public class AutoController {

    // --- CONFIGURATION FOR IMAGE STORAGE ---
    private static final String UPLOAD_DIR = "src/main/resources/static/visitor_photos/";
    private static final String IMAGE_ACCESS_PATH = "/visitor_photos/";

    // --- SERVICES & REPOSITORIES ---
    private final UserService userService;
    private final NotificationService notificationService;
    private final DistrictRepository districtRepo;
    private final TalukaRepository talukaRepo;
    private final SocietyRepository societyRepo;
    private final SocietyDetailRepository societyDetailRepo;
    private final FlatOwnerRepository flatOwnerRepo;
    private final VisitorLogRepository visitorLogRepo;
    private final TenantRepository tenantRepository;
    
    // <-- ADDED MAINTENANCE BILL REPOSITORIES/SERVICES -->
    private final MaintenanceBillRepository maintenanceBillRepo; 
    private final MaintenanceBillService maintenanceBillService; 
    
    // <--- EVENT MANAGEMENT ADDITION (Field) --->
    private final EventService eventService; 

    // CONSTRUCTOR (Includes ALL dependencies)
    public AutoController(UserService userService,
                          NotificationService notificationService,
                          DistrictRepository districtRepo,
                          TalukaRepository talukaRepo,
                          SocietyRepository societyRepo,
                          SocietyDetailRepository societyDetailRepo,
                          FlatOwnerRepository flatOwnerRepo,
                          VisitorLogRepository visitorLogRepo,
                          TenantRepository tenantRepository,
                          MaintenanceBillRepository maintenanceBillRepo,
                          MaintenanceBillService maintenanceBillService,
                          // <--- EVENT MANAGEMENT ADDITION (Parameter) --->
                          EventService eventService) 
                          { 
        this.userService = userService;
        this.notificationService = notificationService;
        this.districtRepo = districtRepo;
        this.talukaRepo = talukaRepo;
        this.societyRepo = societyRepo;
        this.societyDetailRepo = societyDetailRepo;
        this.flatOwnerRepo = flatOwnerRepo;
        this.visitorLogRepo = visitorLogRepo;
        this.tenantRepository = tenantRepository;
        
        // <-- ADDED ASSIGNMENTS -->
        this.maintenanceBillRepo = maintenanceBillRepo;
        this.maintenanceBillService = maintenanceBillService;
        
        // <--- EVENT MANAGEMENT ASSIGNMENT --->
        this.eventService = eventService; 
        
        // Ensure the upload directory exists
        try {
            Files.createDirectories(Paths.get(UPLOAD_DIR));
        } catch (IOException e) {
            System.err.println("Error creating upload directory: " + e.getMessage());
        }
    }

    // =================================================================================
    // =========== CORE APPLICATION METHODS (Registration, Login, Logout) ================
    // =================================================================================
    
    @GetMapping({"/", "/bit"})
    public String showHomePage() { return "index"; }

    @GetMapping("/about")
    public String about() { return "about"; }

    @GetMapping("/contact")
    public String contactPage() { return "contact"; }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        List<District> districts = districtRepo.findAll();
        model.addAttribute("districts", districts);
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user,
                               @RequestParam("district") Long districtId,
                               @RequestParam("taluka") Long talukaId,
                               @RequestParam(value = "society", required = false) Long societyId,
                               @RequestParam(value = "newSociety", required = false) String newSocietyName,
                               @RequestParam("password") String rawPassword) {
                                        
        District district = districtRepo.findById(districtId).orElseThrow(() -> new IllegalArgumentException("Invalid district ID"));
        Taluka taluka = talukaRepo.findById(talukaId).orElseThrow(() -> new IllegalArgumentException("Invalid taluka ID"));

        Society societyToAssign;

        if (societyId != null) {
            societyToAssign = societyRepo.findById(societyId).orElseThrow(() -> new IllegalArgumentException("Invalid society ID"));
        } else if (newSocietyName != null && !newSocietyName.trim().isEmpty()) {
            Society newSociety = new Society();
            newSociety.setName(newSocietyName.trim());
            newSociety.setDistrict(district); 
            newSociety.setTaluka(taluka);       
            societyToAssign = societyRepo.save(newSociety);
        } else {
            throw new IllegalArgumentException("Must select an existing society or provide a new society name.");
        }

        user.setSociety(societyToAssign);
        user.setPassword(rawPassword);
        user.setRole("GENERAL_USER");    
        userService.saveUser(user);
        
        return "redirect:/login";
    }

    @GetMapping("/talukas/{districtId}")
    @ResponseBody
    public List<Taluka> getTalukas(@PathVariable Long districtId) {
        return talukaRepo.findByDistrictId(districtId);
    }

    @GetMapping("/societies/{talukaId}")
    @ResponseBody
    public List<Map<String, String>> getSocietiesByTaluka(@PathVariable Long talukaId) {
        return societyRepo.findByTaluka_Id(talukaId)
                .stream()
                .map(s -> Map.of("id", s.getId().toString(), "name", s.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/login")
    public String showLoginForm() { return "login"; }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        User user = userService.findUserByUsername(username);

        if (user != null && user.getPassword().equals(password)) {
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());
            session.setAttribute("userId", user.getId()); 

            return "redirect:/Welcome";
        } else {
            model.addAttribute("error", "Invalid username or password");
            return "login";
        }
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }


    // =================================================================================
    // =========================== DASHBOARD & UTILITY (UPDATED) =======================
    // =================================================================================

    @GetMapping("/Welcome")
    public String welcomePageWithDashboard(HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role"); // Get user role
        
        if (username == null) { return "redirect:/login"; }

        User user = userService.findUserByUsername(username);
        model.addAttribute("username", username);
        model.addAttribute("currentPage", "welcome"); 
        model.addAttribute("role", role); // Pass role to the view

        if (user != null && user.getSociety() != null) {
            model.addAttribute("societyName", user.getSociety().getName());
        }
        
        // --- FIX: ADDED PLACEHOLDER/DEFAULT DATA FOR DASHBOARD CARDS ---
        // These variables were likely causing the 'null' display in your dashboard screenshot.
        // In a production application, you would replace these with service calls to fetch actual data.
        model.addAttribute("duesAmount", "0.00"); 
        model.addAttribute("unitsOverdue", 0);
        model.addAttribute("resolvedCount", 0);
        model.addAttribute("totalRequests", 0);
        model.addAttribute("successRate", 0);
        // -------------------------------------------------------------------
        
        // Existing Dashboard Data
        model.addAttribute("urgentAlert", "No Lift Access in Tower A!");
        model.addAttribute("unreadCirculars", 5);
        model.addAttribute("collectionMonths", List.of("Jan", "Feb", "Mar", "Apr", "May"));
        model.addAttribute("collectionAmounts", List.of(200000, 250000, 180000, 300000, 220000));

        // <--- EVENT MANAGEMENT MODIFICATION: REMOVED ADMIN CHECK --->
        try {
            // Fetch the list of events with registration counts for ALL users
            List<EventSummaryDTO> eventSummaries = eventService.getDashboardSummary();
            model.addAttribute("eventSummaries", eventSummaries);
            model.addAttribute("showEventDashboard", true); // Flag is set to true unconditionally

            System.out.println("LOG: Event Dashboard data fetch attempted. Events found: " + eventSummaries.size());

        } catch (Exception e) {
            // Important for debugging: check your console if the event section is still missing.
            System.err.println("FATAL ERROR loading event data (Check EventRepository/Service): " + e.getMessage());
            model.addAttribute("eventError", "Could not load event data. Service failure.");
            // We do NOT set showEventDashboard to true on failure, which hides the section.
        }
        // <--- END EVENT MANAGEMENT MODIFICATION --->

        return "Welcome";
    }
 // =================================================================================
    // ==================== NEW: EVENT MANAGEMENT CRUD METHODS =========================
    // =================================================================================

 // Inside AutoController.java, replace your existing methods for these endpoints

    /**
     * Handles GET request to /admin/events/new.
     * Displays the form to create a new event.
     */
    @GetMapping("/admin/events/new")
    public String showEventForm(Model model) {
        model.addAttribute("event", new Event()); 
        return "admin/event_form"; 
    }

    /**
     * Handles POST request to /admin/events/new.
     * Processes the form submission to create a new event.
     */
    @PostMapping("/admin/events/new")
    public String createEvent(@ModelAttribute Event event) {
        eventService.createEvent(event);
        // Redirect back to the dashboard
        return "redirect:/Welcome"; 
    }
    
    // -------------------------------------------------------------------
    // CRITICAL FIX: Event Details View
    // -------------------------------------------------------------------
 
   @GetMapping("/admin/events/{id}/details")
public String viewEventDetails(@PathVariable Long id, Model model, 
                               org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
    try {
        // This is the CRITICAL line that fetches the data!
        Event event = eventService.getEventById(id);
        
        // This is the CRITICAL line that makes 'event.title' available in HTML!
        model.addAttribute("event", event);
        
        return "admin/event_details"; 

    } catch (RuntimeException e) {
        System.err.println("Error viewing event details for ID " + id + ": " + e.getMessage());
        redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        return "redirect:/Welcome"; 
    }
}
    // -------------------------------------------------------------------
    // NEW FEATURE: Photo Upload
    // -------------------------------------------------------------------
    /**
     * Handles POST request for photo upload.
     * Mapped to /admin/events/{eventId}/upload-photo
     */
    @PostMapping("/admin/events/{eventId}/upload-photo")
    public String uploadEventPhoto(@PathVariable Long eventId, 
                                   @RequestParam("file") org.springframework.web.multipart.MultipartFile file, 
                                   org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            eventService.saveEventPhoto(eventId, file);
            redirectAttributes.addFlashAttribute("message", "Event photo uploaded successfully!");
            
        } catch (Exception e) {
            System.err.println("Error uploading photo for event ID " + eventId + ": " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to upload photo: " + e.getMessage());
        }
        
        // Always redirect back to the details page
        return "redirect:/admin/events/" + eventId + "/details";
    }

    // -------------------------------------------------------------------
    // DELETE Operation (The 405 Fix)
    // -------------------------------------------------------------------
    /**
     * Handles DELETE request to /admin/events/{id}/delete
     */
    @DeleteMapping("/admin/events/{id}/delete") 
    public String deleteEvent(@PathVariable Long id) {
        try {
            eventService.deleteEvent(id);
        } catch (Exception e) {
            System.err.println("Error deleting event ID " + id + ": " + e.getMessage());
        }
        return "redirect:/Welcome"; 
    }
    private String formatCurrency(BigDecimal amount) {
        if (amount == null) return "0";
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        return formatter.format(amount).replace("₹", "").trim();
    }
    
    @GetMapping("/show-details")
    public String showDetails(Model model, @SessionAttribute("username") String username) {
        User user = userService.findUserByUsername(username);
        Society society = (user != null) ? user.getSociety() : null;

        if (user == null || society == null) {
            model.addAttribute("societyRoomsMap", Map.of());
            model.addAttribute("buildingRowspanMap", Map.of());
            model.addAttribute("society", new Society());
            return "show-details";
        }
        
        List<SocietyDetail> societyDetails = societyDetailRepo.findBySociety(society);
        
        Map<String, Map<String, List<SocietyDetail>>> buildingFloorMap = societyDetails.stream()
                .collect(Collectors.groupingBy(
                                                    SocietyDetail::getBuildingNo, LinkedHashMap::new,
                                                    Collectors.groupingBy(SocietyDetail::getFloorNo, LinkedHashMap::new, Collectors.toList())
                ));

        Map<String, Integer> buildingRowspanMap = new LinkedHashMap<>();
        for (var building : buildingFloorMap.entrySet()) {
            buildingRowspanMap.put(building.getKey(), building.getValue().size());
        }

        model.addAttribute("societyRoomsMap", buildingFloorMap);
        model.addAttribute("buildingRowspanMap", buildingRowspanMap);
        model.addAttribute("society", society);
        return "show-details";
    }

    @GetMapping("/room-details/{roomId}")
    public String getRoomDetails(@PathVariable Long roomId, Model model) {
        SocietyDetail room = societyDetailRepo.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid room ID: " + roomId));
        
        FlatOwner owner = room.getFlatOwner();
        
        model.addAttribute("room", room);
        model.addAttribute("owner", owner);
        return "room-details";
    }
    
    // =================================================================================
    // ==================== VISITOR MANAGEMENT SYSTEM (VMS) METHODS ======================
    // =================================================================================

    @GetMapping("/visitor-entry")
    public String showVisitorEntryForm(Model model) {
        model.addAttribute("visitorLog", new VisitorLog());
        return "visitor_entry";
    }

    @PostMapping("/log-visitor")
    public String logVisitor(@ModelAttribute VisitorLog visitorLog,
                             @RequestParam("capturedImageBase64") String base64Image,
                             Model model,
                             HttpSession session) {

        if (base64Image == null || base64Image.isEmpty() || base64Image.length() < 50) {
            model.addAttribute("error", "Photo capture is mandatory. Please capture the image.");
            return "visitor_entry";
        }

        String username = (String) session.getAttribute("username");
        User loggedInUser = userService.findUserByUsername(username);

        if (loggedInUser == null || loggedInUser.getSociety() == null || loggedInUser.getSociety().getId() == null) {
            model.addAttribute("error", "Error: Cannot determine society for the logged-in user.");
            return "visitor_entry";
        }

        visitorLog.setSocietyId(loggedInUser.getSociety().getId());

        try {
            String base64Data = base64Image.substring(base64Image.indexOf(",") + 1);
            byte[] imageBytes = Base64.getDecoder().decode(base64Data);
            String uniqueFileName = "visitor_" + System.currentTimeMillis() + ".jpeg";
            Path filePath = Paths.get(UPLOAD_DIR + uniqueFileName);
            Files.write(filePath, imageBytes);

            visitorLog.setPhotoFilename(uniqueFileName);
            visitorLogRepo.save(visitorLog);

            return "redirect:/visitor-log-view";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error saving visitor log: " + e.getMessage());
            return "visitor_entry";
        }
    }

    @GetMapping("/visitor-log-view")
    public String showVisitorLog(Model model) {
        List<VisitorLog> visitorLogList = visitorLogRepo.findAll(); 
        model.addAttribute("visitorLogList", visitorLogList);         
        model.addAttribute("imagePrefix", IMAGE_ACCESS_PATH);

        return "visitor_log_view";
    }

    @PostMapping("/checkout-visitor")
    public String checkoutVisitor(@RequestParam("logId") Long logId) {
        try {
            VisitorLog visitorLog = visitorLogRepo.findById(logId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid log Id:" + logId));

            visitorLog.setTimeOut(java.time.LocalDateTime.now());
            visitorLogRepo.save(visitorLog);

            return "redirect:/visitor-log-view";

        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/visitor-log-view";
        }
    }

    // =================================================================================
    // =========================== RENT PAYMENT & AUTOMATION =============================
    // =================================================================================
    /**
     * HANDLER: GET /rent-payments
     * Displays Rent Dashboard for Tenant or redirects to Admin due list.
     */
    @GetMapping("/rent-payments")
    public String showRentPaymentPage(Model model, Principal principal, HttpSession session) {
        
        String username = (principal != null) ? principal.getName() : (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role");

        if (username == null) {
            return "redirect:/login"; 
        }

        model.addAttribute("currentPage", "rentPayments");
        model.addAttribute("session", session); 

        if ("ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/admin/due-list";
        }

        // --- For Tenant Users ---
        Optional<Tenant> tenantOptional = tenantRepository.findByUsername(username);

        if (tenantOptional.isEmpty()) { 
            model.addAttribute("paymentStatus", "ERROR_NO_TENANT"); 
            System.out.println("LOG: Tenant record NOT FOUND for username: " + username);
            return "rent_dashboard"; 
        }

        Tenant currentTenant = tenantOptional.get();

        String paymentStatus = currentTenant.getRentAmount() > 0.0 ? "DUE" : "PAID";
        
        String formattedDueDate = currentTenant.getDueDate() != null
                ? currentTenant.getDueDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"))
                : "Not Available";

        model.addAttribute("tenant", currentTenant); 
        model.addAttribute("tenantName", currentTenant.getName());
        model.addAttribute("rentAmount", String.format("%.2f", currentTenant.getRentAmount()));
        model.addAttribute("dueDate", formattedDueDate);
        model.addAttribute("paymentStatus", paymentStatus); 

        if ("DUE".equalsIgnoreCase(paymentStatus)) {
            model.addAttribute("paymentLink", "/rent-payments/" + currentTenant.getId());
        } else {
            model.addAttribute("paymentLink", null);
        }

        return "rent_dashboard"; 
    }

    /**
     * Tenant: View Individual Rent Payment Page (Accessed via link from dashboard)
     */
    @GetMapping("/rent-payments/{tenantId}")
    public String showIndividualPaymentPage(@PathVariable Long tenantId, Model model) {
        
        Optional<Tenant> tenantOptional = tenantRepository.findById(tenantId);
        
        if (tenantOptional.isEmpty()) { 
            System.err.println("ERROR: Attempted to access individual payment page for non-existent Tenant ID: " + tenantId);
            model.addAttribute("error", "Tenant record not found for ID: " + tenantId);
            return "error_page"; 
        }

        Tenant tenant = tenantOptional.get();

        String formattedDueDate = tenant.getDueDate() != null
                ? tenant.getDueDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"))
                : "Not Available";

        model.addAttribute("tenant", tenant);
        model.addAttribute("formattedDueDate", formattedDueDate);
        model.addAttribute("paymentLink", "/api/payment/initiate/" + tenantId); // Link to the API below

        return "payment_page"; 
    }
    
    // --- NEW PAYMENT INITIATION API METHOD ---

    /**
     * API: Initiates the actual payment process (e.g., redirects to payment gateway).
     */
    @GetMapping("/api/payment/initiate/{tenantId}")
    @ResponseBody 
    public ResponseEntity<String> initiatePayment(@PathVariable Long tenantId) {
        
        Optional<Tenant> tenantOptional = tenantRepository.findById(tenantId);
        
        if (tenantOptional.isEmpty()) { 
            return ResponseEntity.status(404).body("Error: Tenant not found.");
        }

        Tenant tenant = tenantOptional.get();

        // 1. Log the initiation
        System.out.println("Payment initiation requested for Tenant ID: " + tenantId + 
                             " (Amount: " + tenant.getRentAmount() + ")");

        // For now, return a success message or redirect placeholder
        if (tenant.getRentAmount() > 0.0) {
            return ResponseEntity.ok("Success: Payment initiated for ₹" + tenant.getRentAmount() + 
                                     ". (Would redirect to external gateway now.)");
        } else {
             return ResponseEntity.badRequest().body("Error: Rent is already paid (amount is zero).");
        }
    }


    // --- ADMIN METHODS (Rent) ---

    /**
     * ADMIN: View all rented tenants
     */
    @GetMapping("/admin/all-rented-list")
    public String listAllRentedPeople(Model model, HttpSession session) {
        if (!"ADMIN".equalsIgnoreCase((String) session.getAttribute("role"))) {
            return "redirect:/welcome";
        }

        List<Tenant> allRentedTenants = tenantRepository.findAll();
        model.addAttribute("tenantList", allRentedTenants);
        model.addAttribute("currentPage", "rentPayments");
        return "admin/full_tenant_list";
    }

    /**
     * ADMIN: View tenants with DUE rent
     */
    @GetMapping("/admin/due-list")
    public String listDueTenants(Model model, HttpSession session) {
        if (!"ADMIN".equalsIgnoreCase((String) session.getAttribute("role"))) {
            return "redirect:/welcome";
        }

        List<Tenant> dueTenants = tenantRepository.findByRentAmountGreaterThan(0.0);
        model.addAttribute("dueTenants", dueTenants);
        model.addAttribute("currentPage", "rentPayments");
        return "admin/rent_due_list";
    }

    /**
     * ADMIN: Manually Trigger Rent Notification Job
     */
    @GetMapping("/api/rent/trigger-notifications")
    @ResponseBody
    public ResponseEntity<String> triggerRentNotificationJob(HttpSession session) {
        if (!"ADMIN".equalsIgnoreCase((String) session.getAttribute("role"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Forbidden: Only ADMIN users can manually trigger this job.");
        }

        notificationService.scheduledRentReminderJob();
        return ResponseEntity.ok("Rent notification job manually triggered successfully. Check console output for logs.");
    }
    
    // =================================================================================
    // =========================== SIMPLIFIED BILLING VIEW =============================
    // =================================================================================

    /**
     * SIMPLIFIED: Displays the bill generation form and ALL bills.
     */
    @GetMapping("/bills-management")
    public String showBillsManagement(Model model, HttpSession session) {
        
        // 1. Force Admin View: Set isAdmin to true to display the form
        model.addAttribute("isAdmin", true);
        model.addAttribute("currentPage", "billsManagement");
        
        // 2. Fetch All Bills (EAGER LOADING APPLIED HERE)
        List<MaintenanceBill> billsToShow = maintenanceBillRepo.findAllWithSocietyDetailEagerly();
        
        // 3. Data needed for the Bill Creation Form
        List<SocietyDetail> allUnits = societyDetailRepo.findAll();
        
        // 4. Set Model Attributes
        model.addAttribute("billRequest", new MaintenanceBillRequest()); 
        model.addAttribute("allUnits", allUnits);
        model.addAttribute("billsList", billsToShow);

        return "bills_management"; 
    }
    
    // =================================================================================
    // =========================== MAINTENANCE BILL API ==================================
    // =================================================================================

    /**
     * Handles the AJAX request to create a new maintenance bill.
     * Maps to: /api/maintenance/bills
     */
    @PostMapping("/api/maintenance/bills") 
    @ResponseBody 
    public ResponseEntity<?> createBill(@RequestBody MaintenanceBillRequest billRequest) {
        try {
            // Use your service to create and save the bill
            MaintenanceBill newBill = maintenanceBillService.createNewBill(billRequest);
            
            // Return 201 Created status
            return new ResponseEntity<>(newBill, HttpStatus.CREATED);
            
        } catch (ResourceNotFoundException e) {
            // Return 404 Not Found if the society detail (unit) is missing
            System.err.println("Bill creation failed: Unit not found. Error: " + e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
            
        } catch (Exception e) {
            // CRITICAL FIX: Print the exact binding error message for the 400 error
            System.err.println("FATAL: Bill processing failed (likely 400 Bad Request binding issue). Error: " + e.getMessage());
            e.printStackTrace(); // Print stack trace for debugging the 400 error
            
            // Return 500 Internal Server Error for other issues
            return new ResponseEntity<>("Error processing bill request: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // =================================================================================
    // =========================== PDF DOWNLOAD API ====================================
    // =================================================================================
    
    /**
     * API: Downloads the generated bill as a PDF.
     * Maps to: /api/maintenance/bills/{billId}/download
     */
    @GetMapping("/api/maintenance/bills/{billId}/download")
    public ResponseEntity<byte[]> downloadBillPdf(@PathVariable Long billId) {
        try {
            ByteArrayOutputStream pdfStream = maintenanceBillService.generatePdfReceipt(billId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            String filename = "MaintenanceBill_" + billId + ".pdf";
            headers.setContentDispositionFormData("attachment", filename);
            
            return new ResponseEntity<>(pdfStream.toByteArray(), headers, HttpStatus.OK);
            
        } catch (ResourceNotFoundException e) {
            return new ResponseEntity<>(e.getMessage().getBytes(), HttpStatus.NOT_FOUND);
        } catch (PdfGenerationException e) {
            System.err.println("PDF generation failed: " + e.getMessage());
            return new ResponseEntity<>(e.getMessage().getBytes(), HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            System.err.println("Unexpected error during PDF download: " + e.getMessage());
            return new ResponseEntity<>("Internal Server Error".getBytes(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}