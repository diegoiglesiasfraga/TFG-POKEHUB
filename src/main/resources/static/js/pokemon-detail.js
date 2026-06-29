document.addEventListener('DOMContentLoaded', function () {
    const movesSection = document.getElementById('pokemon-moves');
    const generationSelect = document.getElementById('move-generation');
    const moveTabs = Array.from(document.querySelectorAll('[data-move-tab]'));
    const movePanels = Array.from(document.querySelectorAll('.pokemon-move-panel'));
    const pokemonDetailLinks = Array.from(document.querySelectorAll('[data-pokemon-detail-link]'));

    if (!movesSection || !generationSelect || moveTabs.length === 0 || movePanels.length === 0) {
        return;
    }

    let currentGeneration = generationSelect.value;
    let currentMethod = movesSection.dataset.selectedMethod || resolveInitialMethod();

    applySelection(currentGeneration, currentMethod, false);

    moveTabs.forEach(function (moveTab) {
        moveTab.addEventListener('click', function (event) {
            event.preventDefault();

            const selectedMethod = moveTab.dataset.method;

            if (!selectedMethod) {
                return;
            }

            currentMethod = selectedMethod;
            applySelection(currentGeneration, currentMethod, true);
        });
    });

    generationSelect.addEventListener('change', function () {
        currentGeneration = generationSelect.value;
        applySelection(currentGeneration, currentMethod, true);
    });

    function applySelection(generation, method, updateUrl) {
        moveTabs.forEach(function (moveTab) {
            moveTab.classList.toggle('pokemon-move-tab--active', moveTab.dataset.method === method);
        });

        movePanels.forEach(function (movePanel) {
            const matchesSelection = movePanel.dataset.generation === generation
                    && movePanel.dataset.method === method;

            movePanel.classList.toggle('pokemon-move-panel--active', matchesSelection);
            movePanel.hidden = !matchesSelection;
        });

        updatePokemonDetailLinks(generation, method);

        if (updateUrl && window.history && window.history.replaceState) {
            const currentUrl = new URL(window.location.href);
            currentUrl.searchParams.set('generation', generation);
            currentUrl.searchParams.set('method', method);
            window.history.replaceState(null, '', currentUrl.pathname + currentUrl.search + currentUrl.hash);
        }
    }

    function resolveInitialMethod() {
        const activeMoveTab = moveTabs.find(function (moveTab) {
            return moveTab.classList.contains('pokemon-move-tab--active');
        });

        return activeMoveTab ? activeMoveTab.dataset.method : 'LEVEL_UP';
    }

    function updatePokemonDetailLinks(generation, method) {
        pokemonDetailLinks.forEach(function (pokemonDetailLink) {
            const updatedUrl = new URL(pokemonDetailLink.href, window.location.origin);
            updatedUrl.searchParams.set('generation', generation);
            updatedUrl.searchParams.set('method', method);
            pokemonDetailLink.href = updatedUrl.pathname + updatedUrl.search;
        });
    }
});
