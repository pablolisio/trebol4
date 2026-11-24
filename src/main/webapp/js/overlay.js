function showOverlay() {
    $("button").prop("disabled", true).addClass("disabled"); //cualquier button
    $("a").prop("disabled", true).addClass("disabled"); //cualquier a que simula ser button
    $("a").removeAttr("href"); //para que al hacerle click al link no haga nada
    $("a").prop("onclick", null).off("click"); //para que al hacerle click al link no haga nada
    //$("input").prop("disabled", true).addClass("disabled"); //cualquier input ----->>> este no anda!
    //$("textarea").prop("disabled", true).addClass("disabled"); //cualquier textarea
    //$("select").prop("disabled", true).addClass("disabled"); //cualquier select
    $("#master-container").addClass("overlay");
    $("#centerPageSpinnerForOverlay").removeClass("hidden");
}

$(document).on("submit", "form", function (event) {
        const form = this;

        if (form.dataset.submitting === "true") {
            event.preventDefault();
            event.stopImmediatePropagation();
            return false;
        }

        form.dataset.submitting = "true";
        showOverlay();
});