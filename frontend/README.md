# Frontend

This is a combination of things that can be used as they are, and incredibly contrived examples.

## Main tools used

- [React](https://react.dev/)
- [React-query](https://tanstack.com/query/latest/docs/framework/react/overview),
  to manage synchronization of state between frontend and backend
- [Wouter](https://github.com/molefrog/wouter), a minimal SPA navigation library
- [ESLint](https://eslint.org/docs/latest/use/core-concepts/)
- [Vitest](https://vitest.dev/guide/)
- [Testing library](https://testing-library.com/docs/), specifically for
  [React](https://testing-library.com/docs/react-testing-library/intro/)

## To run

### Install dependencies

```bash
npm install
```
- [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react/README.md)
  uses [Babel](https://babeljs.io/) for Fast Refresh
- [@vitejs/plugin-react-swc](https://github.com/vitejs/vite-plugin-react-swc) uses [SWC](https://swc.rs/) for Fast
  Refresh

## Instalación de bibliotecas
Para que el contenedor compile correctamente, es necesario ejecutar el archivo de bash `install-dependencies.sh`, que se encuentra en esta misma carpeta. La ejecución debe ser por consola, posicionado dentro de la carpeta `/front`.

### Dev server

1. Modify [the frontend specific env file](./.env) (Note this is completely
   unrelated to the docker compose .env file)
2. Run

   ```bash
   npm run dev
   ```

3. Access the server at http://localhost:5173/
4. The UI will run with no dependencies on other projects, but it requires the
   backend to do anything other than show errors

### Tests

```bash
npm test
```
