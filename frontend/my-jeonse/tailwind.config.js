import daisyui from "daisyui";
import themes from "daisyui/src/theming/themes.js";

/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,ts,jsx,tsx}"],

  theme: {
    extend: {},
  },

  plugins: [daisyui],

  daisyui: {
    themes: [
      {
        light: {
          ...themes["light"],

          primary: "#2563EB",
          "primary-content": "#FFFFFF",
        },
      },
    ],
    darkTheme: "light",
  },
};
