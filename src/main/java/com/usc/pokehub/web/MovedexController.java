package com.usc.pokehub.web;

import com.usc.pokehub.domain.MoveCategory;
import com.usc.pokehub.domain.Move;
import com.usc.pokehub.service.MoveService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Locale;

@Controller
public class MovedexController {

    private final MoveService moveService;

    public MovedexController(MoveService moveService) {
        this.moveService = moveService;
    }

    @GetMapping("/movedex")
    public String movedex(@RequestParam(required = false) String name,
                          @RequestParam(name = "type", required = false) List<String> typeCodes,
                          @RequestParam(name = "category", required = false) List<MoveCategory> categories,
                          @RequestParam(required = false) Integer minPower,
                          @RequestParam(required = false) Integer maxPower,
                          @RequestParam(required = false) Integer minAccuracy,
                          @RequestParam(required = false) Integer maxAccuracy,
                          Model model) {
        String searchTerm = name == null ? "" : name.trim();
        List<String> selectedTypes = sanitizeTypeCodes(typeCodes);
        List<MoveCategory> selectedCategories = categories == null ? List.of() : categories;
        Integer[] normalizedPowerRange = normalizeRange(minPower, maxPower);
        Integer[] normalizedAccuracyRange = normalizeRange(minAccuracy, maxAccuracy);
        boolean hasActiveSearch = !searchTerm.isBlank()
                || !selectedTypes.isEmpty()
                || !selectedCategories.isEmpty()
                || normalizedPowerRange[0] != null
                || normalizedPowerRange[1] != null
                || normalizedAccuracyRange[0] != null
                || normalizedAccuracyRange[1] != null;

        List<Move> moves = moveService.findMoves(
                searchTerm,
                selectedTypes,
                selectedCategories,
                normalizedPowerRange[0],
                normalizedPowerRange[1],
                normalizedAccuracyRange[0],
                normalizedAccuracyRange[1]
        );

        model.addAttribute("moves", moves);
        model.addAttribute("name", searchTerm);
        model.addAttribute("selectedTypes", selectedTypes);
        model.addAttribute("selectedCategories", selectedCategories);
        model.addAttribute("minPower", normalizedPowerRange[0]);
        model.addAttribute("maxPower", normalizedPowerRange[1]);
        model.addAttribute("minAccuracy", normalizedAccuracyRange[0]);
        model.addAttribute("maxAccuracy", normalizedAccuracyRange[1]);
        model.addAttribute("hasActiveSearch", hasActiveSearch);
        model.addAttribute("showAdvancedFilters", !selectedTypes.isEmpty()
                || !selectedCategories.isEmpty()
                || normalizedPowerRange[0] != null
                || normalizedPowerRange[1] != null
                || normalizedAccuracyRange[0] != null
                || normalizedAccuracyRange[1] != null);

        return "movedex";
    }

    private List<String> sanitizeTypeCodes(List<String> typeCodes) {
        if (typeCodes == null) {
            return List.of();
        }

        return typeCodes.stream()
                .filter(typeCode -> typeCode != null && !typeCode.isBlank())
                .map(typeCode -> typeCode.trim().toUpperCase(Locale.ROOT))
                .distinct()
                .toList();
    }

    private Integer[] normalizeRange(Integer minValue, Integer maxValue) {
        Integer sanitizedMinValue = sanitizeRangeValue(minValue);
        Integer sanitizedMaxValue = sanitizeRangeValue(maxValue);

        if (sanitizedMinValue != null && sanitizedMaxValue != null && sanitizedMinValue > sanitizedMaxValue) {
            return new Integer[]{sanitizedMaxValue, sanitizedMinValue};
        }

        return new Integer[]{sanitizedMinValue, sanitizedMaxValue};
    }

    private Integer sanitizeRangeValue(Integer value) {
        if (value == null || value < 0) {
            return null;
        }

        return value;
    }
}
