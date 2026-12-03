
package com.stadium.stadiumRewarding;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Comparator;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;

@Controller
public class PreferenceController {

    private final StandConfig standConfig;
    private final PreferenceRepository preferenceRepository;
    private final StandRepository standRepository;
    private final RewardRepository rewardRepository;
    private final ReservedSeatRepository reservedSeatRepository;

    public PreferenceController(
            StandConfig standConfig,
            PreferenceRepository preferenceRepository,
            StandRepository standRepository,
            RewardRepository rewardRepository,
            ReservedSeatRepository reservedSeatRepository) {

        this.standConfig = standConfig;
        this.preferenceRepository = preferenceRepository;
        this.standRepository = standRepository;
        this.rewardRepository = rewardRepository;
        this.reservedSeatRepository = reservedSeatRepository;
    }

    @GetMapping("/")
    public String showPreferencePage(Model model) {

        List<Stand> databaseStands = standRepository.findAll();
        List<Preference> preferences =
                preferenceRepository.findAllByOrderByLastNameAsc();

        List<StandSummaryDTO> summary = new ArrayList<>();

        for (Stand stand : databaseStands) {

            long preferredCount = preferences.stream()
                    .filter(p -> p.getStand() != null
                            && p.getStand().getStandId()
                                    .equals(stand.getStandId()))
                    .count();

            BigDecimal estimatedEarnings =
                    stand.getDiscountPrice()
                            .multiply(BigDecimal.valueOf(preferredCount));

            summary.add(new StandSummaryDTO(
                    stand.getStandName(),
                    stand.getAvailableSeats(),
                    stand.getDiscountPrice(),
                    preferredCount,
                    estimatedEarnings));
        }

        model.addAttribute("stands", summary);
        model.addAttribute("preference", preferences);

        return "preference";
    }

    @PostMapping("/add")
    public String addPreference(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String firstOccupation,
            @RequestParam(required = false) String preferredStand,
            @RequestParam(required = false) String reservationTime,
            Model model) {

        if (firstName == null || firstName.isBlank()
                || lastName == null || lastName.isBlank()
                || email == null || email.isBlank()
                || phone == null || phone.isBlank()
                || firstOccupation == null || firstOccupation.isBlank()
                || preferredStand == null || preferredStand.isBlank()
                || reservationTime == null || reservationTime.isBlank()) {

            model.addAttribute("error", "All fields are required.");
            return showPreferencePage(model);
        }

        List<Preference> existingPreferences =
                preferenceRepository.findAllByOrderByLastNameAsc();

        boolean duplicate = existingPreferences.stream()
                .anyMatch(p ->
                        p.getFirstName().equalsIgnoreCase(firstName.trim())
                        && p.getLastName().equalsIgnoreCase(lastName.trim()));

        if (duplicate) {
            model.addAttribute(
                    "error",
                    "A preference already exists for "
                            + firstName.trim() + " " + lastName.trim() + ".");

            return showPreferencePage(model);
        }

        LocalDateTime parsedReservationTime;

        try {
            parsedReservationTime = LocalDateTime.parse(reservationTime);
        } catch (DateTimeParseException e) {
            model.addAttribute(
                    "error",
                    "Please select a valid reservation date and time.");

            return showPreferencePage(model);
        }

        String standName = preferredStand.trim().toUpperCase();

        if (standName.startsWith("EAST")) {
            standName = "East";
        } else if (standName.startsWith("WEST")) {
            standName = "West";
        } else if (standName.startsWith("SOUTH")) {
            standName = "South";
        } else if (standName.startsWith("NORTH")) {
            standName = "North";
        } else {
            model.addAttribute("error", "Please select a valid stand.");
            return showPreferencePage(model);
        }

        Optional<Stand> selectedStand =
                standRepository.findByStandName(standName);

        if (selectedStand.isEmpty()) {
            model.addAttribute(
                    "error",
                    "The selected stand was not found in the database. "
                            + "Please ensure the four stands have been added.");

            return showPreferencePage(model);
        }

        Preference preference = new Preference();

        preference.setFirstName(firstName.trim());
        preference.setLastName(lastName.trim());
        preference.setEmail(email.trim());
        preference.setPhone(phone.trim());
        preference.setFirstOccupation(firstOccupation.trim());
        preference.setStand(selectedStand.get());
        preference.setReservationTime(parsedReservationTime);

        preferenceRepository.save(preference);

        model.addAttribute("success", "Preference added successfully.");

        return showPreferencePage(model);
    }
    
    @PostMapping("/import")
    @Transactional
    public ResponseEntity<?> importPreferences(
            @RequestBody List<PreferenceImportDTO> records) {

        if (records == null || records.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "The import file contains no records."));
        }

        List<Preference> newPreferences = new ArrayList<>();
        Set<String> names = new HashSet<>();

        for (PreferenceImportDTO record : records) {

            if (record == null
                    || isBlank(record.getFirstName())
                    || isBlank(record.getLastName())
                    || isBlank(record.getEmail())
                    || isBlank(record.getPhone())
                    || isBlank(record.getFirstOccupation())
                    || isBlank(record.getPreferredStand())
                    || isBlank(record.getReservationTime())) {

                return ResponseEntity.badRequest()
                        .body(Map.of("error",
                                "Every imported record must contain all required fields."));
            }

            String firstName = record.getFirstName().trim();
            String lastName = record.getLastName().trim();

            String nameKey = firstName.toLowerCase(Locale.ROOT)
                    + "|" + lastName.toLowerCase(Locale.ROOT);

            if (!names.add(nameKey)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error",
                                "Duplicate name found in import: "
                                        + firstName + " " + lastName));
            }

            String standName = record.getPreferredStand()
                    .trim().toUpperCase(Locale.ROOT);

            switch (standName) {
                case "EAST":
                    standName = "East";
                    break;
                case "WEST":
                    standName = "West";
                    break;
                case "SOUTH":
                    standName = "South";
                    break;
                case "NORTH":
                    standName = "North";
                    break;
                default:
                    return ResponseEntity.badRequest()
                            .body(Map.of("error",
                                    "Invalid preferred stand for "
                                            + firstName + " " + lastName));
            }

            Optional<Stand> selectedStand =
                    standRepository.findByStandName(standName);

            if (selectedStand.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error",
                                "Stand not found: " + standName));
            }

            LocalDateTime reservationTime;

            try {
                reservationTime =
                        LocalDateTime.parse(record.getReservationTime());
            } catch (DateTimeParseException e) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error",
                                "Invalid reservation date/time for "
                                        + firstName + " " + lastName));
            }

            Preference preference = new Preference();
            preference.setFirstName(firstName);
            preference.setLastName(lastName);
            preference.setEmail(record.getEmail().trim());
            preference.setPhone(record.getPhone().trim());
            preference.setFirstOccupation(
                    record.getFirstOccupation().trim());
            preference.setStand(selectedStand.get());
            preference.setReservationTime(reservationTime);

            newPreferences.add(preference);
        }

        rewardRepository.deleteAllInBatch();
        preferenceRepository.deleteAllInBatch();

        preferenceRepository.saveAll(newPreferences);

        return ResponseEntity.ok(Map.of(
                "message", "Preferences imported successfully.",
                "importedCount", newPreferences.size()
        ));
    }
    
    @PostMapping("/import-append")
    @Transactional
    public ResponseEntity<?> importAndAppend (
    		@RequestBody List<PreferenceImportDTO> records) {
    	
    	if (records == null || records.isEmpty()) {
    		return ResponseEntity.badRequest()
    				.body(Map.of(
    						"error",
    						"The import file contains no records."));
    	}
    	
    	List<Preference> newPreferences = new ArrayList<>();
    	Set<String> namesInImport = new HashSet<>();
    	Set<String> duplicateNames = new LinkedHashSet<>();
    	
    	List<Preference> existingPreferences = 
    			preferenceRepository.findAll();
    	
    	Set<String> existingNames = new HashSet<>();
    	
    	for (Preference existing : existingPreferences) {
    		existingNames.add(
    				nameKey(existing.getFirstName(), existing.getLastName()));
    	}
    	
    	for (PreferenceImportDTO record : records) {
    		
    		 if (record == null
    	                || isBlank(record.getFirstName())
    	                || isBlank(record.getLastName())
    	                || isBlank(record.getEmail())
    	                || isBlank(record.getPhone())
    	                || isBlank(record.getFirstOccupation())
    	                || isBlank(record.getPreferredStand())
    	                || isBlank(record.getReservationTime())) {
    			 
    			 return ResponseEntity.badRequest()
    					 .body(Map.of(
    							 "error",
    							 "Every record must contain all required fields."));
    		 }
    		 
    		 String firstName = record.getFirstName().trim();
    		 String lastName = record.getLastName().trim();
    		 String key = nameKey(firstName, lastName);
    		 
    		 if (existingNames.contains(key)
    				 || !namesInImport.add(key)) {
    			 duplicateNames.add(firstName + " " + lastName);
    			 continue;
    		 }
    		 
    		 String standName =
    				 record.getPreferredStand().trim().toUpperCase(Locale.ROOT);
    		 
    		 switch (standName) {
	    		 case "EAST":
	                 standName = "East";
	                 break;
	             case "WEST":
	                 standName = "West";
	                 break;
	             case "SOUTH":
	                 standName = "South";
	                 break;
	             case "NORTH":
	                 standName = "North";
	                 break;
                 default:
                	 return ResponseEntity.badRequest()
                			 .body(Map.of(
                					 "error",
                					 "Invalid preferred stand for " + firstName + " " + lastName));
    		 }
    		 
    		 Optional<Stand> selectedStand = 
    				 standRepository.findByStandName(standName);
    		 
    		 if (selectedStand.isEmpty()) {
    			 return ResponseEntity.badRequest()
    					 .body(Map.of(
    							 "error",
    							 "Stand not found: " +  standName));
    		 }
    		 
    		 LocalDateTime reservationTime;
    		 
    		 try {
    			 reservationTime = LocalDateTime.parse(
    					 record.getReservationTime());
    		 } catch (DateTimeParseException e) {
    			 return ResponseEntity.badRequest()
    					 .body(Map.of(
    							 "error",
    							 "Invalid reservation date/time for " + firstName + " " + lastName));
    		 }
    		 
    		 Preference preference = new Preference();
    		 preference.setFirstName(firstName);
    		 preference.setLastName(lastName);
    		 preference.setEmail(record.getEmail().trim());
    		 preference.setPhone(record.getPhone().trim());
    		 preference.setFirstOccupation(
	                record.getFirstOccupation().trim());
    		 preference.setStand(selectedStand.get());
    		 preference.setReservationTime(reservationTime);

    		 newPreferences.add(preference);
    	}
    	
    	if (!duplicateNames.isEmpty()) {
    		return ResponseEntity.badRequest()
    				.body(Map.of(
							 "error",
							 "Import and Append cancelled. Duplicate names: " + String.join(", ", duplicateNames)));
    	}
    	
    	preferenceRepository.saveAll(newPreferences);
    	
    	return ResponseEntity.ok(Map.of(
    			"message", "Preferences appended successfully.",
    			"importedCount", newPreferences.size()
    			));
    }
    
    private String nameKey(String firstName, String lastName) {
    	return firstName.trim().toLowerCase(Locale.ROOT)
    			+ "|" + lastName.trim().toLowerCase(Locale.ROOT);
    }
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
    
    @PostMapping("/reward")
    @Transactional
    public String generateRewards() {
    	
    	rewardRepository.deleteAllInBatch();
    	
    	List<Preference> preferences = preferenceRepository.findAll();
    	
    	List<Reward> newRewards = new ArrayList<>();
    	
    	List<Preference> eastPreferences = preferences.stream()
    			.filter(p -> p.getStand().getStandName().equalsIgnoreCase("East"))
    			.sorted(Comparator.comparing(Preference::getReservationTime))
    			.toList();
    	
    	assignRewards(eastPreferences, "East", 3, newRewards);
    	
    	List<Preference> westPreferences = preferences.stream()
    			.filter (p -> p.getStand().getStandName().equalsIgnoreCase("West"))
    			.sorted(Comparator.comparing(Preference::getReservationTime))
    			.toList();
    	
    	assignRewards(westPreferences, "West", 3, newRewards);
    	
    	List<Preference> southPreferences = new ArrayList<>(
    			preferences.stream()
    				.filter(p -> p.getStand().getStandName().equalsIgnoreCase("South"))
    				.toList()
		);
    	
    	java.util.Collections.shuffle(southPreferences);
    	assignRewards(southPreferences, "South", 5, newRewards);
    	
    	List<Preference> northPreferences = new ArrayList<>(
    			preferences.stream()
    				.filter(p -> p.getStand().getStandName().equalsIgnoreCase("North"))
    				.toList()
		);
    	
    	List<Preference> northSelected = new ArrayList<>();
    	
    	List<Preference> candidates = new ArrayList<>(northPreferences);
    	
    	List<ReservedSeat> northSeats = 
    			reservedSeatRepository.findByStand_StandName("North");
    	
    	int northLimit = Math.min(Math.min(candidates.size(), northSeats.size()), 5);
    	
    	for (int i = 0; i < northLimit; i++) {
    		
    		double totalWeight = candidates.stream()
    				.mapToDouble(p ->
    					"MLT".equalsIgnoreCase(p.getFirstOccupation()) ? 0.8 : 0.2)
    				.sum();
    		
    		double randomValue = 
    				ThreadLocalRandom.current().nextDouble(totalWeight);
    		
    		double cumulativeWeight = 0;
    		Preference selected = null;
    		
    		for (Preference candidate : candidates) {
    			
    			double weight =
    					"MLT".equalsIgnoreCase(candidate.getFirstOccupation()) ? 0.8 : 0.2;
    			
    			cumulativeWeight += weight;
    			
    			if (randomValue < cumulativeWeight) {
    				selected = candidate;
    				break;
    			}
    		}
    		
    		if (selected != null) {
    			northSelected.add(selected);
    			candidates.remove(selected);
    		}
    	}
    			
    	assignRewards(northSelected, "North", 5, newRewards);
    	
    	rewardRepository.saveAll(newRewards);
    	
    	return "redirect:/reward-page";
    }
    
    @GetMapping("/reward-page")
    @Transactional(readOnly = true)
    public String showRewardPage(Model model) {
    	List<Reward> rewards = rewardRepository.findAll();
    	
    	rewards.sort(Comparator.comparing(
    			reward -> reward.getPreference()
    						.getStand()
    						.getStandName()
    	));
    	
    	model.addAttribute("rewards", rewards);
    	
    	return ("reward");
    }
    
    private void assignRewards (
    		List<Preference> selectedPreferences,
    		String standName,
    		int maxWinners,
    		List<Reward> rewards) {
    	
    			List<ReservedSeat> seats = 
    					new ArrayList<>(
    							reservedSeatRepository.findByStand_StandName(standName));
			seats.sort(Comparator.comparing(ReservedSeat::getSeatNumber));
			
			int count = Math.min(
					Math.min(selectedPreferences.size(), seats.size()),maxWinners);
    				
			for (int i = 0; i < count; i++) {
				
				Reward reward = new Reward();
				
				reward.setPreference(selectedPreferences.get(i));
				reward.setSeat(seats.get(i));
				
				rewards.add(reward);
			}
	}
}