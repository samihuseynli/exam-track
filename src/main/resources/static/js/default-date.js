document.addEventListener('DOMContentLoaded', function () {
	const dateInput = document.getElementById('date');

	if (dateInput === null) {
		return;
	}

	const now = new Date();

	// Get local date parts
	const year = now.getFullYear();
	const month = String(now.getMonth() + 1).padStart(2, '0'); // Months are 0-indexed
	const day = String(now.getDate()).padStart(2, '0');
	const hours = String(now.getHours()).padStart(2, '0');
	const minutes = String(now.getMinutes()).padStart(2, '0');

	// Combine them in the required format: YYYY-MM-DDTHH:mm
	const formattedDateTime = `${year}-${month}-${day}T${hours}:${minutes}`;

	dateInput.value = formattedDateTime;
});
