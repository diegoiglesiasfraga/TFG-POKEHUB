document.addEventListener('DOMContentLoaded', function () {
    const teamBuilderData = window.teamBuilderData || {};
    const pokemons = (teamBuilderData.pokemons || []).map(function (pokemon) {
        return {
            ...pokemon,
            searchName: normalizeSearchText(pokemon.name),
            numberLabel: String(pokemon.number).padStart(4, '0')
        };
    });
    const types = teamBuilderData.types || [];
    const effectiveness = teamBuilderData.effectiveness || {};
    const selectedTeam = {};
    const placeholderImage = findPlaceholderImage();

    configureAutocomplete();
    configureLoadButtons();
    loadInitialTeam();
    updateCoverageTable();

    function configureAutocomplete() {
        document.querySelectorAll('.autocomplete input[type="text"]').forEach(function (input) {
            const slot = input.dataset.index;
            const suggestionsContainer = document.getElementById('suggestions' + slot);

            input.selectedIndex = -1;

            input.addEventListener('input', function () {
                const query = normalizeSearchText(input.value);
                removeSelectedPokemon(slot);
                updateSlotImages(slot, null);
                clearSuggestions(suggestionsContainer);

                if (!query) {
                    updateCoverageTable();
                    return;
                }

                const matches = pokemons
                    .filter(function (pokemon) {
                        return pokemon.searchName.startsWith(query);
                    })
                    .slice(0, 5);

                renderSuggestions(matches, input, suggestionsContainer);
                updateCoverageTable();
            });

            input.addEventListener('keydown', function (event) {
                const suggestionItems = suggestionsContainer.querySelectorAll('.suggestion');

                if (event.key === 'Enter') {
                    event.preventDefault();

                    if (suggestionItems.length > 0 && input.selectedIndex > -1) {
                        selectPokemon(suggestionItems[input.selectedIndex].pokemonOption, input, suggestionsContainer);
                    } else {
                        loadPokemonFromInput(input);
                    }

                    return;
                }

                if (event.key === 'ArrowDown') {
                    if (suggestionItems.length === 0) {
                        return;
                    }

                    event.preventDefault();
                    input.selectedIndex = (input.selectedIndex + 1) % suggestionItems.length;
                    updateSuggestionSelection(suggestionItems, input.selectedIndex);
                } else if (event.key === 'ArrowUp') {
                    if (suggestionItems.length === 0) {
                        return;
                    }

                    event.preventDefault();
                    input.selectedIndex = (input.selectedIndex - 1 + suggestionItems.length) % suggestionItems.length;
                    updateSuggestionSelection(suggestionItems, input.selectedIndex);
                }
            });

            input.addEventListener('blur', function () {
                window.setTimeout(function () {
                    if (!input.value.trim()) {
                        clearSlot(slot, true);
                        updateCoverageTable();
                    }

                    clearSuggestions(suggestionsContainer);
                }, 120);
            });
        });

        document.addEventListener('click', function (event) {
            if (!event.target.closest('.autocomplete')) {
                document.querySelectorAll('.autocomplete-suggestions').forEach(clearSuggestions);
            }
        });
    }

    function configureLoadButtons() {
        document.querySelectorAll('.load-pokemon-button').forEach(function (button) {
            button.addEventListener('click', function () {
                const input = document.querySelector('.autocomplete input[data-index="' + button.dataset.index + '"]');

                if (input) {
                    loadPokemonFromInput(input);
                }
            });
        });
    }

    function loadInitialTeam() {
        (teamBuilderData.initialTeam || []).slice(0, 6).forEach(function (pokemonNumber, index) {
            const pokemon = findPokemonByNumber(pokemonNumber);

            if (!pokemon) {
                return;
            }

            const slot = String(index + 1);
            const input = document.querySelector('.autocomplete input[data-index="' + slot + '"]');
            selectedTeam[slot] = pokemon;

            if (input) {
                input.value = pokemon.name;
            }

            updateSlotImages(slot, pokemon);
        });
    }

    function renderSuggestions(matches, input, suggestionsContainer) {
        matches.forEach(function (pokemon) {
            const suggestionItem = document.createElement('div');
            suggestionItem.classList.add('suggestion');
            suggestionItem.textContent = pokemon.name + ' #' + pokemon.numberLabel;
            suggestionItem.pokemonOption = pokemon;

            suggestionItem.addEventListener('mousedown', function (event) {
                event.preventDefault();
                selectPokemon(pokemon, input, suggestionsContainer);
            });

            suggestionsContainer.appendChild(suggestionItem);
        });
    }

    function selectPokemon(pokemon, input, suggestionsContainer) {
        const slot = input.dataset.index;
        selectedTeam[slot] = pokemon;
        input.value = pokemon.name;
        input.selectedIndex = -1;
        clearSuggestions(suggestionsContainer);
        updateSlotImages(slot, pokemon);
        updateCoverageTable();
    }

    function loadPokemonFromInput(input) {
        const slot = input.dataset.index;
        const suggestionsContainer = document.getElementById('suggestions' + slot);
        const pokemon = findExactPokemon(input.value);

        if (!pokemon) {
            clearSlot(slot, true);
            clearSuggestions(suggestionsContainer);
            updateCoverageTable();
            input.focus();
            return;
        }

        selectPokemon(pokemon, input, suggestionsContainer);
    }

    function clearSlot(slot, clearInput) {
        removeSelectedPokemon(slot);

        if (clearInput) {
            const input = document.querySelector('.autocomplete input[data-index="' + slot + '"]');
            if (input) {
                input.value = '';
            }
        }

        updateSlotImages(slot, null);
    }

    function removeSelectedPokemon(slot) {
        delete selectedTeam[slot];
    }

    function updateSlotImages(slot, pokemon) {
        document.querySelectorAll('.pokemon-img[data-index="' + slot + '"]').forEach(function (image) {
            image.src = pokemon ? pokemon.imagePath : placeholderImage;
            image.alt = pokemon ? pokemon.name : '';
        });

        document.querySelectorAll('.table-pokemon-name[data-index="' + slot + '"]').forEach(function (nameElement) {
            nameElement.textContent = pokemon ? pokemon.name : 'Pokemon';
        });
    }

    function updateCoverageTable() {
        types.forEach(function (type) {
            let weakTotal = 0;
            let resistantTotal = 0;

            for (let slot = 1; slot <= 6; slot++) {
                const cell = document.querySelector(
                    '.coverage-cell[data-attacking-type="' + type.code + '"][data-slot="' + slot + '"]'
                );
                const pokemon = selectedTeam[String(slot)];

                if (!cell) {
                    continue;
                }

                resetCoverageCell(cell);

                if (!pokemon) {
                    continue;
                }

                const multiplier = calculateDefensiveMultiplier(type.code, pokemon);
                cell.textContent = formatMultiplier(multiplier);
                cell.classList.add(multiplierCssClass(multiplier));

                if (multiplier > 1) {
                    weakTotal++;
                } else if (multiplier < 1) {
                    resistantTotal++;
                }
            }

            updateTotalCell('weak-total', type.code, weakTotal);
            updateTotalCell('resist-total', type.code, resistantTotal);
        });
    }

    function calculateDefensiveMultiplier(attackingTypeCode, pokemon) {
        const row = effectiveness[attackingTypeCode] || {};
        let multiplier = Number(row[pokemon.primaryType.code] || 1);

        if (pokemon.secondaryType) {
            multiplier *= Number(row[pokemon.secondaryType.code] || 1);
        }

        return multiplier;
    }

    function resetCoverageCell(cell) {
        cell.textContent = '';
        cell.classList.remove(
            'effect-double-weak',
            'effect-weak',
            'effect-neutral',
            'effect-resistant',
            'effect-double-resistant',
            'effect-immune'
        );
    }

    function updateTotalCell(className, attackingTypeCode, value) {
        const cell = document.querySelector('.' + className + '[data-attacking-type="' + attackingTypeCode + '"]');

        if (cell) {
            cell.textContent = value;
        }
    }

    function findExactPokemon(value) {
        const normalizedValue = normalizeSearchText(value);

        if (!normalizedValue) {
            return null;
        }

        return pokemons.find(function (pokemon) {
            return pokemon.searchName === normalizedValue || normalizeSearchText(pokemon.slug) === normalizedValue;
        }) || null;
    }

    function findPokemonByNumber(pokemonNumber) {
        return pokemons.find(function (pokemon) {
            return Number(pokemon.number) === Number(pokemonNumber);
        }) || null;
    }

    function updateSuggestionSelection(items, selectedIndex) {
        items.forEach(function (item, index) {
            item.classList.toggle('selected', index === selectedIndex);
        });
    }

    function clearSuggestions(suggestionsContainer) {
        if (suggestionsContainer) {
            suggestionsContainer.innerHTML = '';
        }
    }

    function formatMultiplier(multiplier) {
        if (sameMultiplier(multiplier, 4)) {
            return 'x4';
        }

        if (sameMultiplier(multiplier, 2)) {
            return 'x2';
        }

        if (sameMultiplier(multiplier, 0.5)) {
            return 'x1/2';
        }

        if (sameMultiplier(multiplier, 0.25)) {
            return 'x1/4';
        }

        if (sameMultiplier(multiplier, 0)) {
            return 'x0';
        }

        return 'x1';
    }

    function multiplierCssClass(multiplier) {
        if (sameMultiplier(multiplier, 4)) {
            return 'effect-double-weak';
        }

        if (sameMultiplier(multiplier, 2)) {
            return 'effect-weak';
        }

        if (sameMultiplier(multiplier, 0.5)) {
            return 'effect-resistant';
        }

        if (sameMultiplier(multiplier, 0.25)) {
            return 'effect-double-resistant';
        }

        if (sameMultiplier(multiplier, 0)) {
            return 'effect-immune';
        }

        return 'effect-neutral';
    }

    function sameMultiplier(value, expected) {
        return Math.abs(value - expected) < 0.001;
    }

    function normalizeSearchText(value) {
        return (value || '').trim().toLowerCase();
    }

    function findPlaceholderImage() {
        const placeholder = document.querySelector('.pokemon-img');
        return placeholder ? placeholder.getAttribute('src') : '';
    }
});
