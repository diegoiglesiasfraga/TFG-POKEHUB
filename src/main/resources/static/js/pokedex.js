document.addEventListener('DOMContentLoaded', function () {
    const busquedaAvanzadaSection = document.querySelector('.busqueda-avanzada');
    const busquedaAvanzadaContent = document.querySelector('.busqueda-avanzada-content');
    const flechaIcono = document.querySelector('.flecha-icono');

    if (busquedaAvanzadaSection && busquedaAvanzadaContent && flechaIcono) {
        syncAdvancedFiltersState();

        busquedaAvanzadaSection.addEventListener('click', function () {
            busquedaAvanzadaContent.classList.toggle('show');
            syncAdvancedFiltersState();
        });
    }

    const button = document.getElementById('mostrar-mas-btn');
    const pokemonList = document.querySelector('.pokemon-list');

    if (!button || !pokemonList) {
        return;
    }

    button.addEventListener('click', async function () {
        const offset = parseInt(button.dataset.offset, 10);
        const limit = parseInt(button.dataset.limit, 10);

        button.disabled = true;
        const originalText = button.textContent;
        button.textContent = 'Cargando...';

        try {
            const response = await fetch(`/api/pokemon?offset=${offset}&limit=${limit}`, {
                method: 'GET',
                headers: {
                    'Accept': 'application/json'
                }
            });

            if (!response.ok) {
                throw new Error('No se pudo cargar mas Pokemon');
            }

            const data = await response.json();

            data.pokemon.forEach(function (pokemon) {
                pokemonList.insertAdjacentHTML('beforeend', buildPokemonCard(pokemon));
            });

            button.dataset.offset = String(offset + data.pokemon.length);

            if (!data.hasMore || data.pokemon.length === 0) {
                button.remove();
            } else {
                button.textContent = originalText;
                button.disabled = false;
            }
        } catch (error) {
            console.error(error);
            button.textContent = originalText;
            button.disabled = false;
            alert('Hubo un problema al cargar mas Pokemon.');
        }
    });

    function syncAdvancedFiltersState() {
        flechaIcono.classList.toggle('rotated', busquedaAvanzadaContent.classList.contains('show'));
    }

    function buildPokemonCard(pokemon) {
        const secondaryTypeHtml = pokemon.secondaryTypeIconPath
            ? `<img src="${pokemon.secondaryTypeIconPath}" width="35" height="35" alt="${pokemon.secondaryTypeDisplayName}">`
            : '';

        return `
                <li class="pokemon-card">
                    <figure>
                        <a href="${pokemon.detailPath}">
                            <img src="${pokemon.imagePath}" alt="${pokemon.name}">
                        </a>
                        <figcaption>
                            <div class="pokemon-info">
                                <span class="pokemon-number">N.º ${String(pokemon.number).padStart(4, '0')}</span>
                                <span class="pokemon-name">${pokemon.name}</span>
                            </div>

                            <div class="pokemon-types">
                                <img src="${pokemon.primaryTypeIconPath}" width="35" height="35" alt="${pokemon.primaryTypeDisplayName}">
                                ${secondaryTypeHtml}
                            </div>
                        </figcaption>
                    </figure>
                </li>
              `;
    }
});
