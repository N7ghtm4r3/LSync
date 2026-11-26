const sqlWasmPath = require.resolve("sql.js/dist/sql-wasm.wasm").replace(/\\/g, "/");

config.files.push({
    pattern: sqlWasmPath,
    included: false,
    served: true,
    watched: false
});
config.proxies["/sql-wasm.wasm"] = "/absolute" + sqlWasmPath;
