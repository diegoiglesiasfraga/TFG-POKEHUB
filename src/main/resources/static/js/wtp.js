document.addEventListener('DOMContentLoaded', function () {
    const wtpData = window.wtpData || {};
    const pokemons = (wtpData.pokemons || []).map(function (pokemon) {
        return {
            ...pokemon,
            searchName: normalizeSearchText(pokemon.name),
            searchSlug: normalizeSearchText(pokemon.slug),
            numberLabel: String(pokemon.number).padStart(4, '0')
        };
    });
    const input = document.getElementById('wtp-answer-input');
    const suggestionsContainer = document.getElementById('wtp-suggestions');

    if (!input || !suggestionsContainer) {
        return;
    }

    input.selectedIndex = -1;

    input.addEventListener('input', function () {
        const query = normalizeSearchText(input.value);
        clearSuggestions();

        if (!query) {
            return;
        }

        const matches = pokemons
            .filter(function (pokemon) {
                return pokemon.searchName.startsWith(query) || pokemon.searchSlug.startsWith(query);
            })
            .slice(0, 5);

        renderSuggestions(matches);
    });

    input.addEventListener('keydown', function (event) {
        const suggestionItems = suggestionsContainer.querySelectorAll('.suggestion');

        if (event.key === 'Enter' && suggestionItems.length > 0 && input.selectedIndex > -1) {
            event.preventDefault();
            selectPokemon(suggestionItems[input.selectedIndex].pokemonOption);
            return;
        }

        if (event.key === 'ArrowDown') {
            if (suggestionItems.length === 0) {
                return;
            }

            event.preventDefault();
            input.selectedIndex = (input.selectedIndex + 1) % suggestionItems.length;
            updateSuggestionSelection(suggestionItems);
        } else if (event.key === 'ArrowUp') {
            if (suggestionItems.length === 0) {
                return;
            }

            event.preventDefault();
            input.selectedIndex = (input.selectedIndex - 1 + suggestionItems.length) % suggestionItems.length;
            updateSuggestionSelection(suggestionItems);
        }
    });

    input.addEventListener('blur', function () {
        window.setTimeout(clearSuggestions, 120);
    });

    document.addEventListener('click', function (event) {
        if (!event.target.closest('.wtp-autocomplete')) {
            clearSuggestions();
        }
    });

    function renderSuggestions(matches) {
        matches.forEach(function (pokemon) {
            const suggestionItem = document.createElement('div');
            suggestionItem.classList.add('suggestion');
            suggestionItem.textContent = pokemon.name + ' #' + pokemon.numberLabel;
            suggestionItem.pokemonOption = pokemon;

            suggestionItem.addEventListener('mousedown', function (event) {
                event.preventDefault();
                selectPokemon(pokemon);
            });

            suggestionsContainer.appendChild(suggestionItem);
        });
    }

    function selectPokemon(pokemon) {
        input.value = pokemon.name;
        input.selectedIndex = -1;
        clearSuggestions();
        input.focus();
    }

    function updateSuggestionSelection(items) {
        items.forEach(function (item, index) {
            item.classList.toggle('selected', index === input.selectedIndex);
        });
    }

    function clearSuggestions() {
        suggestionsContainer.innerHTML = '';
        input.selectedIndex = -1;
    }

    function normalizeSearchText(value) {
        return (value || '')
            .trim()
            .toLowerCase()
            .normalize('NFD')
            .replace(/[\u0300-\u036f]/g, '');
    }
});
