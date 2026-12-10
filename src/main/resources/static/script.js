
// Load recent searches when the page opens
document.addEventListener("DOMContentLoaded", function () {

    const searchInput = document.querySelector(
        'input[name="city"]'
    );

    const searchForm = document.querySelector(".search-box");

    const historyContainer = document.getElementById("history-list");

    let recentCities = JSON.parse(
        localStorage.getItem("recentCities")
    ) || [];

    // Display recent searches
    function displayHistory() {

        historyContainer.innerHTML = "";

        if (recentCities.length === 0) {
            historyContainer.innerHTML =
                "<p class='empty-history'>No recent searches yet.</p>";
            return;
        }

        recentCities.forEach(function (city) {

            const button = document.createElement("button");

            button.className = "history-item";
            button.textContent = "📍 " + city;

            button.addEventListener("click", function () {
                searchInput.value = city;
                searchForm.submit();
            });

            historyContainer.appendChild(button);

        });
    }

    // Save a searched city
    searchForm.addEventListener("submit", function () {

        const city = searchInput.value.trim();

        if (city === "") {
            return;
        }

        recentCities = recentCities.filter(function (item) {
            return item.toLowerCase() !== city.toLowerCase();
        });

        recentCities.unshift(city);

        // Keep only the last five cities
        recentCities = recentCities.slice(0, 5);

        localStorage.setItem(
            "recentCities",
            JSON.stringify(recentCities)
        );

    });

    // Clear history
    document.getElementById("clear-history")
        .addEventListener("click", function () {

            recentCities = [];

            localStorage.removeItem("recentCities");

            displayHistory();
        });

    displayHistory();

});
