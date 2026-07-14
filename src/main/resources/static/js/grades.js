document.addEventListener("DOMContentLoaded", () => {
    // All tab buttons
    const tabs = document.querySelectorAll(".grade");

	//All grade input fields
	const inputs = document.querySelectorAll(".grade");

    // All content sections
    const sections = document.querySelectorAll(".type-section");

	//The form
	const form = document.querySelector(".grade-form");

    if (tabs.length === 0) return;



	sections.forEach(section => {
		section.querySelectorAll("input,textarea").forEach(input => {
			if (input.type === "radio" && !input.checked) {
				return;
			}
			if(input.value !== "") {
				console.log("input", input.value);

				const targetId = section.id;
				const tab = Array.from(tabs).find(t => t.dataset.target === targetId);
				if (tab) {
					sections.forEach(sec => {
						sec.classList.remove("active")
						sec.querySelectorAll("input, textarea").forEach(inp => {
							console.log(inp + "disabled");
							inp.disabled = true;
						});
					});

					tabs.forEach(t => t.classList.remove("active"));
					tab.classList.add("active");

					section.classList.add("active");

					section.querySelectorAll("input, textarea").forEach(inp => {
						inp.disabled = false;
						console.log(inp + "enabled");
					});
				}
			}
		})
	})


	sections.forEach(section => {
		if(!section.classList.contains("active")) {
			console.log("Sup");
			const targetId = section.id;
			const tab = Array.from(tabs).find(t => t.dataset.target === targetId);
			if (tab) {
				section.querySelectorAll("input, textarea").forEach(inp => {
					console.log(inp + "disabled");
					inp.disabled = true;
				});

				tab.classList.remove("active");
			}
		}
	})

    tabs.forEach(tab => {
        tab.addEventListener("click", () => {

            // Remove active class from all tabs
            tabs.forEach(t => t.classList.remove("active"));
            tab.classList.add("active");

            // Hide all sections
            sections.forEach(sec => {
				sec.classList.remove("active")
				sec.querySelectorAll("input, textarea").forEach(inp => {
					console.log(inp + "disabled");
					inp.disabled = true;
				});
			});

            // Show selected section
            const targetId = tab.dataset.target;
            const targetSection = document.getElementById(targetId);

            if (targetSection) {
                targetSection.classList.add("active");

				targetSection.querySelectorAll("input, textarea").forEach(inp => {
					inp.disabled = false;
					console.log(inp + "enabled");
				});
            }
        });
    });
});
