document.addEventListener('DOMContentLoaded', function () {
    const teamModal = document.getElementById('pokemon-team-modal');
    const teamSlotInput = document.getElementById('profile-team-slot-number');
    const profileForm = document.querySelector('.profile-card-form');
    const profileSaveRow = document.querySelector('.profile-save-row');
    const initialProfileState = profileForm ? serializeProfileForm(profileForm) : '';

    document.querySelectorAll('.pokemon-profile-slot').forEach(function (slotButton) {
        slotButton.addEventListener('click', function () {
            if (teamSlotInput) {
                teamSlotInput.value = slotButton.dataset.slotNumber || '1';
            }

            openModal(teamModal);
        });
    });

    if (profileForm && profileSaveRow) {
        profileForm.addEventListener('input', updateProfileSaveButton);
        profileForm.addEventListener('change', updateProfileSaveButton);
        updateProfileSaveButton();
    }

    document.querySelectorAll('[data-modal-open]').forEach(function (button) {
        button.addEventListener('click', function () {
            openModal(document.getElementById(button.dataset.modalOpen));
        });
    });

    document.querySelectorAll('[data-modal-close]').forEach(function (button) {
        button.addEventListener('click', function () {
            closeModal(button.closest('.profile-modal'));
        });
    });

    document.querySelectorAll('.profile-modal').forEach(function (modal) {
        modal.addEventListener('click', function (event) {
            if (event.target === modal) {
                closeModal(modal);
            }
        });
    });

    document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape') {
            document.querySelectorAll('.profile-modal:not([hidden])').forEach(closeModal);
        }
    });

    if (document.body.dataset.openPasswordModal === 'true') {
        openModal(document.getElementById('password-modal'));
    }

    function openModal(modal) {
        if (modal) {
            modal.hidden = false;
        }
    }

    function closeModal(modal) {
        if (modal) {
            modal.hidden = true;
        }
    }

    function updateProfileSaveButton() {
        const currentProfileState = serializeProfileForm(profileForm);
        profileSaveRow.classList.toggle('profile-save-row--hidden', currentProfileState === initialProfileState);
    }

    function serializeProfileForm(form) {
        return Array.from(new FormData(form).entries())
            .filter(function (entry) {
                return entry[0] !== '_csrf';
            })
            .sort(function (firstEntry, secondEntry) {
                return firstEntry[0].localeCompare(secondEntry[0]);
            })
            .map(function (entry) {
                return entry[0] + '=' + entry[1];
            })
            .join('&');
    }
});
