document.addEventListener("DOMContentLoaded", () => {
  const toggle = document.getElementById("nav-toggle");
  const navBar = document.querySelector(".navBar"); // matches your HTML/CSS
  const logo = document.querySelector(".header-logo");

  if (!toggle || !navBar) return;

  const openIcon = toggle.querySelector(".menu-icon.open");
  const closeIcon = toggle.querySelector(".menu-icon.close");

  // Ensure initial state
  if (openIcon) openIcon.style.display = "block";
  if (closeIcon) closeIcon.style.display = "none";

  toggle.addEventListener("click", () => {
    const isOpen = navBar.classList.toggle("is-open");

    if (logo) {
      logo.classList.toggle("is-open", isOpen);
    }

    if (openIcon && closeIcon) {
      openIcon.style.display = isOpen ? "none" : "block";
      closeIcon.style.display = isOpen ? "block" : "none";
    }
  });

  // USER DROPDOWN
  const userMenu = document.querySelector(".user-menu");
  if (userMenu) {
    const toggleBtn = userMenu.querySelector(".user-toggle");
    const dropdown = userMenu.querySelector(".user-dropdown");
    if (!toggleBtn || !dropdown) return;

    toggleBtn.addEventListener("click", (e) => {
      e.stopPropagation();
      dropdown.classList.toggle("show");
    });

    document.addEventListener("click", () => {
      dropdown.classList.remove("show");
    });
  }
});
