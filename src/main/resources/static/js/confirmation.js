document.addEventListener('DOMContentLoaded', function () {
	window.getDeleteConfirmation = function(context) {
		return window.getConfirmation("delete", context);
	}

	window.getLeaveConfirmation = function(context) {
		return window.getConfirmation("leave", context);
	}

	window.getRemoveConfirmation = function(context) {
		return window.getConfirmation("remove", context);
	}

	window.getConfirmation = function(action, subject) {
		return confirm(`Are you sure you want to ${action} this ${subject}?`);
	}
});
