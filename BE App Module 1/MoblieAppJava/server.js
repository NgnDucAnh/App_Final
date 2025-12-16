const express = require("express");
const admin = require("firebase-admin");
const serviceAccount = require("./creds.json");
const cors = require("cors");

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount),
});

const app = express();
const port = 3000;

app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

const userRouter = require("./routers/users");
const universitiesRouter = require("./routers/universities");
const majorsRouter = require("./routers/majors");

app.use("/users", userRouter);
app.use("/universities", universitiesRouter);
app.use("/majors", majorsRouter);

app.listen(port, () => {
  console.log(`Server listening at http://localhost:${port}`);
});
