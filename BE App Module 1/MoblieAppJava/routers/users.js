const express = require("express");
const admin = require("firebase-admin");
const bcrypt = require("bcrypt");
const nodemailer = require("nodemailer");
const db = admin.firestore();
const router = express.Router();

const transporter = nodemailer.createTransport({
  service: "gmail",
  auth: {
    user: "my.app.otp.sender@gmail.com",
    pass: "uwij flrb kycr jbxo", 
  },
});

async function getUserDocByEmail(email) {
  const snapshot = await db.collection("users").where("email", "==", email).limit(1).get();
  if (snapshot.empty) {
    return null;
  }
  return snapshot.docs[0];
}

async function getUserFavouriteCollection(email) {
  const userDoc = await getUserDocByEmail(email);
  if (!userDoc) {
    return null;
  }
  return userDoc.ref.collection("favourites");
}

router.post("/signup", async (req, res) => {
  try {
    const { email, password, username } = req.body;
    if (!email || !password || !username) {
      return res.status(400).json({ message: "Vui lòng cung cấp đầy đủ email, mật khẩu và username." });
    }

    if (password.length < 6) {
      return res.status(400).json({ message: "Mật khẩu phải có ít nhất 6 ký tự." });
    }

    const usersRef = db.collection("users");
    const emailSnapshot = await usersRef.where("email", "==", email).get();
    if (!emailSnapshot.empty) {
      return res.status(409).json({ message: "Email này đã được sử dụng." });
    }

    const salt = await bcrypt.genSalt(10);
    const hashedPassword = await bcrypt.hash(password, salt);
    const newUser = {
      email,
      username,
      password: hashedPassword,
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
    };
    const docRef = await usersRef.add(newUser);
    res.status(201).json({
      message: "Tạo tài khoản thành công!",
      userId: docRef.id,
    });
  } catch (error) {
    console.error("Lỗi khi đăng ký:", error);
    res.status(500).json({ message: "Lỗi server khi đăng ký." });
  }
});

router.post("/login", async (req, res) => {
  try {
    const { email, password } = req.body;
    console.log("Body nhận từ client:", req.body);

    const userInfo = await db
      .collection("users")
      .where("email", "==", email)
      .get();

    if (userInfo.empty) {
      return res
        .status(401)
        .json({ message: "Email hoặc mật khẩu không đúng" });
    }

    const doc = userInfo.docs[0];
    const user = doc.data();

    const isPasswordValid = await bcrypt.compare(password, user.password);

 if (!isPasswordValid) {
  return res
    .status(401)
    .json({ message: "Email hoặc mật khẩu không đúng" });
}

    const otp = Math.floor(100000 + Math.random() * 900000).toString();
    const otpExpires = new Date(Date.now() + 5 * 60 * 1000); 

    await transporter.sendMail({
      from: '"Tên Ứng Dụng Của Bạn" <my.app.otp.sender@gmail.com>', 
      to: user.email, 
      subject: "Mã xác thực OTP",
      text: `Mã OTP của bạn là: ${otp}. Mã này sẽ hết hạn sau 5 phút.`,
      html: `<b>Mã OTP của bạn là: ${otp}</b><p>Mã này sẽ hết hạn sau 5 phút.</p>`,
    });

    await doc.ref.update({
      otp: otp,
      otpExpires: otpExpires,
    });

    res.status(200).json({
      message: "Yêu cầu xác thực OTP",
    });

  } catch (error) {
    console.error("Lỗi khi đăng nhập hoặc gửi OTP:", error);
    if (error.code === 'EENVELOPE') {
         return res.status(500).json({ message: "Lỗi cấu hình email server. Không thể gửi OTP." });
    }
    res.status(500).json({ message: "Lỗi server" });
  }
});

router.post("/verify-otp", async (req, res) => {
  try {
    const { email, otp } = req.body;

    if (!email || !otp) {
      return res
        .status(400)
        .json({ message: "Vui lòng cung cấp email và OTP" });
    }

    const userInfo = await db
      .collection("users")
      .where("email", "==", email)
      .get();

    if (userInfo.empty) {
      return res.status(404).json({ message: "Không tìm thấy người dùng" });
    }

    const doc = userInfo.docs[0];
    const user = doc.data();

    if (!user.otp || !user.otpExpires) {
      return res.status(400).json({ message: "Chưa yêu cầu OTP" });
    }

    if (user.otp !== otp) {
      return res.status(401).json({ message: "Mã OTP không hợp lệ" });
    }

    const otpExpires = user.otpExpires.toDate ? user.otpExpires.toDate() : new Date(user.otpExpires);
    
    if (new Date() > otpExpires) {
      return res.status(401).json({ message: "Mã OTP đã hết hạn" });
    }

    await doc.ref.update({
      otp: admin.firestore.FieldValue.delete(),
      otpExpires: admin.firestore.FieldValue.delete(),
    });

    res.status(200).json({
      message: "Xác thực thành công",
    });

  } catch (error) {
    console.error("Lỗi khi xác thực OTP:", error);
    res.status(500).json({ message: "Lỗi server" });
  }
});


router.post("/google-login", async (req, res) => {
  try {
    const { email, uid, username, photoUrl } = req.body;

    if (!email) {
      return res.status(400).json({ message: "Thiếu email." });
    }

    const usersRef = db.collection("users");
    const snapshot = await usersRef.where("email", "==", email).limit(1).get();

    if (!snapshot.empty) {
      const userDoc = snapshot.docs[0];

      return res.status(200).json({
        message: "Google Login thành công", 
        userId: userDoc.id,
        username: userDoc.data().username
      });
    } else {
      const newUser = {
        email: email,
        username: username || "Người dùng Google", 
        googleUid: uid, 
        avatar: photoUrl || "",
        createdAt: admin.firestore.FieldValue.serverTimestamp(),
      };

      const docRef = await usersRef.add(newUser);

      return res.status(201).json({
        message: "Google Login thành công",
        userId: docRef.id
      });
    }
  } catch (error) {
    console.error("Lỗi Google Login:", error);
    res.status(500).json({ message: "Lỗi server khi đồng bộ Google." });
  }
});

router.post("/facebook-login", async (req, res) => {
  try {
    const { email, uid, username, photoUrl } = req.body;

    if (!email) {
      return res.status(400).json({ 
        message: "Không tìm thấy email. Vui lòng kiểm tra quyền truy cập email trên Facebook." 
      });
    }

    const usersRef = db.collection("users");
    const snapshot = await usersRef.where("email", "==", email).limit(1).get();

    if (!snapshot.empty) {
      const userDoc = snapshot.docs[0];

      return res.status(200).json({
        message: "Facebook Login thành công",
        userId: userDoc.id,
        username: userDoc.data().username
      });
    } else {
      const newUser = {
        email: email,
        username: username || "Người dùng Facebook",
        facebookUid: uid, 
        avatar: photoUrl || "",
        createdAt: admin.firestore.FieldValue.serverTimestamp(),
      };

      const docRef = await usersRef.add(newUser);

      return res.status(201).json({
        message: "Facebook Login thành công",
        userId: docRef.id
      });
    }
  } catch (error) {
    console.error("Lỗi Facebook Login:", error);
    res.status(500).json({ message: "Lỗi server khi đồng bộ Facebook." });
  }
});

router.post("/profile", async (req, res) => {
  try {
    const { email } = req.body;
    if (!email) {
      return res.status(400).json({ message: "Thiếu email để định danh người dùng." });
    }
    const snapshot = await db.collection("users").where("email", "==", email).limit(1).get();
    if (snapshot.empty) {
      return res.status(404).json({ message: "Không tìm thấy người dùng." });
    }
    const userData = snapshot.docs[0].data();
    delete userData.password;
    res.status(200).json(userData);
  } catch (error) {
    console.error("Lỗi khi lấy profile:", error);
    res.status(500).json({ message: "Lỗi server." });
  }
});

router.put("/profile", async (req, res) => {
  try {
    const { email, username, dateOfBirth, phoneNumber, address } = req.body;
    if (!email) {
      return res.status(400).json({ message: "Thiếu email để định danh người dùng." });
    }
    const snapshot = await db.collection("users").where("email", "==", email).limit(1).get();
    if (snapshot.empty) {
      return res.status(404).json({ message: "Không tìm thấy người dùng để cập nhật." });
    }
    const userDoc = snapshot.docs[0];
    const updatedData = { username, dateOfBirth, phoneNumber, address };
    await userDoc.ref.update(updatedData);
    res.status(200).json({ message: "Cập nhật thông tin thành công!" });
  } catch (error) {
    console.error("Lỗi khi cập nhật profile:", error);
    res.status(500).json({ message: "Lỗi server." });
  }
});

router.put("/account/password", async (req, res) => {
  try {
    const { email, currentPassword, newPassword } = req.body;
    if (!email || !currentPassword || !newPassword) {
      return res.status(400).json({ message: "Vui lòng cung cấp đầy đủ thông tin." });
    }
    if (newPassword.length < 6) {
      return res.status(400).json({ message: "Mật khẩu mới phải có ít nhất 6 ký tự." });
    }

    const usersRef = db.collection("users");
    const snapshot = await usersRef.where("email", "==", email).limit(1).get();
    if (snapshot.empty) {
      return res.status(404).json({ message: "Không tìm thấy người dùng." });
    }
    const userDoc = snapshot.docs[0];
    const user = userDoc.data();

    const isPasswordCorrect = await bcrypt.compare(currentPassword, user.password);
    if (!isPasswordCorrect) {
      return res.status(401).json({ message: "Mật khẩu hiện tại không đúng." });
    }

    const salt = await bcrypt.genSalt(10);
    const hashedNewPassword = await bcrypt.hash(newPassword, salt);
    await userDoc.ref.update({ password: hashedNewPassword });

    res.status(200).json({ message: "Thay đổi mật khẩu thành công!" });
  } catch (error) {
    console.error("Lỗi khi thay đổi mật khẩu:", error);
    res.status(500).json({ message: "Lỗi server." });
  }
});

router.get("/favourites", async (req, res) => {
  try {
    const { email } = req.query;
    if (!email) {
      return res.status(400).json({ message: "Thiếu email." });
    }
    const favouritesRef = await getUserFavouriteCollection(email);
    if (!favouritesRef) {
      return res.status(404).json({ message: "Không tìm thấy người dùng." });
    }

    const snapshot = await favouritesRef.orderBy("createdAt", "desc").get();
    const favourites = snapshot.docs.map((doc) => {
      const data = doc.data();
      return {
        schoolId: doc.id,
        schoolName: data.schoolName || "",
        location: data.location || "",
        imageUrl: data.imageUrl || "",
        createdAt: data.createdAt ? data.createdAt.toDate().toISOString() : null,
      };
    });
    res.status(200).json({ favourites });
  } catch (error) {
    console.error("Lỗi khi lấy favourites:", error);
    res.status(500).json({ message: "Không thể lấy danh sách yêu thích." });
  }
});

router.get("/favourites/status", async (req, res) => {
  try {
    const { email, schoolId } = req.query;
    if (!email || !schoolId) {
      return res.status(400).json({ message: "Thiếu email hoặc schoolId." });
    }
    const favouritesRef = await getUserFavouriteCollection(email);
    if (!favouritesRef) {
      return res.status(404).json({ message: "Không tìm thấy người dùng." });
    }
    const doc = await favouritesRef.doc(schoolId).get();
    res.status(200).json({ isFavourite: doc.exists });
  } catch (error) {
    console.error("Lỗi kiểm tra trạng thái favourite:", error);
    res.status(500).json({ message: "Không thể kiểm tra trạng thái yêu thích." });
  }
});

router.post("/favourites", async (req, res) => {
  try {
    const { email, schoolId, schoolName, location, imageUrl } = req.body;
    if (!email || !schoolId || !schoolName) {
      return res.status(400).json({ message: "Thiếu email, schoolId hoặc schoolName." });
    }

    const favouritesRef = await getUserFavouriteCollection(email);
    if (!favouritesRef) {
      return res.status(404).json({ message: "Không tìm thấy người dùng." });
    }

    await favouritesRef.doc(schoolId).set({
      schoolId,
      schoolName,
      location: location || "",
      imageUrl: imageUrl || "",
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
    });

    res.status(200).json({ message: "Đã thêm vào danh sách yêu thích." });
  } catch (error) {
    console.error("Lỗi khi thêm favourite:", error);
    res.status(500).json({ message: "Không thể thêm vào danh sách yêu thích." });
  }
});

router.delete("/favourites", async (req, res) => {
  try {
    const email = req.body.email || req.query.email;
    const schoolId = req.body.schoolId || req.query.schoolId;
    if (!email || !schoolId) {
      return res.status(400).json({ message: "Thiếu email hoặc schoolId." });
    }
    const favouritesRef = await getUserFavouriteCollection(email);
    if (!favouritesRef) {
      return res.status(404).json({ message: "Không tìm thấy người dùng." });
    }

    await favouritesRef.doc(schoolId).delete();
    res.status(200).json({ message: "Đã xóa khỏi danh sách yêu thích." });
  } catch (error) {
    console.error("Lỗi khi xóa favourite:", error);
    res.status(500).json({ message: "Không thể xóa khỏi danh sách yêu thích." });
  }
});

module.exports = router;

