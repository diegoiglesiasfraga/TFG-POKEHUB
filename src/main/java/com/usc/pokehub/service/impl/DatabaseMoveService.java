package com.usc.pokehub.service.impl;

import com.usc.pokehub.domain.Move;
import com.usc.pokehub.domain.MoveCategory;
import com.usc.pokehub.repository.MoveRepository;
import com.usc.pokehub.service.MoveService;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class DatabaseMoveService implements MoveService {

    private final MoveRepository moveRepository;

    public DatabaseMoveService(MoveRepository moveRepository) {
        this.moveRepository = moveRepository;
    }

    @Override
    public List<Move> findMoves(String name) {
        return findMoves(name, List.of(), List.of(), null, null, null, null);
    }

    @Override
    public List<Move> findMoves(String name,
                                List<String> typeCodes,
                                List<MoveCategory> categories,
                                Integer minPower,
                                Integer maxPower,
                                Integer minAccuracy,
                                Integer maxAccuracy) {
        String sanitizedName = name == null ? "" : name.trim();
        List<String> sanitizedTypeCodes = sanitizeTypeCodes(typeCodes);
        List<MoveCategory> sanitizedCategories = categories == null ? List.of() : categories;
        Integer[] normalizedPowerRange = normalizeRange(minPower, maxPower);
        Integer[] normalizedAccuracyRange = normalizeRange(minAccuracy, maxAccuracy);

        Specification<Move> specification = Specification.where(hasName(sanitizedName))
                .and(hasType(sanitizedTypeCodes))
                .and(hasCategory(sanitizedCategories))
                .and(hasPowerBetween(normalizedPowerRange[0], normalizedPowerRange[1]))
                .and(hasAccuracyBetween(normalizedAccuracyRange[0], normalizedAccuracyRange[1]));

        return moveRepository.findAll(specification, Sort.by(Sort.Direction.ASC, "name"));
    }

    private Specification<Move> hasName(String name) {
        if (name == null || name.isBlank()) {
            return noFilter();
        }

        return (root, criteriaQuery, criteriaBuilder) -> criteriaBuilder.like(
                criteriaBuilder.lower(root.get("name")),
                name.toLowerCase(Locale.ROOT) + "%"
        );
    }

    private Specification<Move> hasType(List<String> typeCodes) {
        if (typeCodes == null || typeCodes.isEmpty()) {
            return noFilter();
        }

        return (root, criteriaQuery, criteriaBuilder) -> root.join("type").get("code").in(typeCodes);
    }

    private Specification<Move> hasCategory(List<MoveCategory> categories) {
        if (categories == null || categories.isEmpty()) {
            return noFilter();
        }

        return (root, criteriaQuery, criteriaBuilder) -> root.get("category").in(categories);
    }

    private Specification<Move> hasPowerBetween(Integer minPower, Integer maxPower) {
        if (minPower == null && maxPower == null) {
            return noFilter();
        }

        return (root, criteriaQuery, criteriaBuilder) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();

            if (minPower != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("power"), minPower));
            }

            if (maxPower != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("power"), maxPower));
            }

            return criteriaBuilder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
    }

    private Specification<Move> hasAccuracyBetween(Integer minAccuracy, Integer maxAccuracy) {
        if (minAccuracy == null && maxAccuracy == null) {
            return noFilter();
        }

        return (root, criteriaQuery, criteriaBuilder) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();

            if (minAccuracy != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("accuracy"), minAccuracy));
            }

            if (maxAccuracy != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("accuracy"), maxAccuracy));
            }

            return criteriaBuilder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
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

    private Specification<Move> noFilter() {
        return (root, criteriaQuery, criteriaBuilder) -> criteriaBuilder.conjunction();
    }
}
