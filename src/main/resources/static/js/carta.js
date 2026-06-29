(() => {
    const card = document.querySelector(".carta");

    if (!card) {
        return;
    }

    const image = card.querySelector("img");

    if (!image) {
        return;
    }

    let shine = card.querySelector(".shine");

    if (!shine) {
        shine = document.createElement("div");
        shine.classList.add("shine");
        card.appendChild(shine);
    }

    card.addEventListener("pointerenter", () => {
        shine.style.opacity = "0.55";
    });

    card.addEventListener("pointermove", event => {
        const rect = card.getBoundingClientRect();
        const x = (event.clientX - rect.left) / rect.width;
        const y = (event.clientY - rect.top) / rect.height;
        const rotateX = (0.5 - y) * 24;
        const rotateY = (x - 0.5) * 24;
        const distanceX = x - 0.5;
        const distanceY = y - 0.5;
        const distance = Math.sqrt(distanceX * distanceX + distanceY * distanceY);
        const shineOpacity = Math.max(0.4, 0.9 - distance);

        image.style.transform = `rotateX(${rotateX}deg) rotateY(${rotateY}deg) scale(1.02)`;
        shine.style.opacity = shineOpacity.toString();
        shine.style.backgroundPosition = `${x * 100}% ${y * 100}%`;
    });

    card.addEventListener("pointerleave", () => {
        image.style.transform = "rotateX(0deg) rotateY(0deg) scale(1)";
        shine.style.opacity = "0";
    });
})();
