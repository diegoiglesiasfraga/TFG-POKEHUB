document.addEventListener('DOMContentLoaded', function () {
    const feedbackMessages = document.querySelectorAll('.feedback, .profile-message');

    feedbackMessages.forEach(function (message) {
        window.setTimeout(function () {
            message.classList.add('is-dismissing');
            window.setTimeout(function () {
                message.hidden = true;
            }, 400);
        }, 4500);
    });
});
