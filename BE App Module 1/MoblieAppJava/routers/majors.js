const express = require("express");
const admin = require("firebase-admin");
const db = admin.firestore();
const router = express.Router();

router.get("/", async (req, res) => {
  try {
    const majorsSnapshot = await db.collectionGroup("majors").get();

    if (majorsSnapshot.empty) {
      console.log("Không tìm thấy document nào trong collection group 'majors'.");
      return res.status(404).json({ message: "Không tìm thấy dữ liệu ngành học/trường học." });
    }
    const universitiesMap = new Map();

    majorsSnapshot.forEach((doc) => {
      const data = doc.data();

      if (data.universityName && data.majorName) {
        const uniName = data.universityName;
        const uniId = data.universityId || null;
        const major = data.majorName;

        if (!universitiesMap.has(uniName)) {
          universitiesMap.set(uniName, {
            universityId: uniId,
            majors: new Set()
          });
        }

        universitiesMap.get(uniName).majors.add(major);
      }
    });

    const result = [];
    universitiesMap.forEach((value, key) => {
      const majorsArray = [...value.majors].sort(); 
      
      result.push({
        universityName: key,
        universityId: value.universityId,
        majors: majorsArray
      });
    });

    result.sort((a, b) => a.universityName.localeCompare(b.universityName));

    res.status(200).json(result);

  } catch (error) {
    console.error("Lỗi khi lấy danh sách trường và ngành học:", error);
    res.status(500).json({ message: "Lỗi server" });
  }
});

router.get("/majors-list", async (req, res) => {
  try {
    const majorsSnapshot = await db.collection("nganh").get();

    if (majorsSnapshot.empty) {
      return res.status(200).json([]);
    }

    const result = majorsSnapshot.docs.map((doc) => {
      const data = doc.data();
      return {
        id: doc.id,    
        name: data.name   
      };
    });

    result.sort((a, b) => {
        const nameA = a.name || "";
        const nameB = b.name || "";
        return nameA.localeCompare(nameB);
    });

    res.status(200).json(result);

  } catch (error) {
    console.error("Lỗi khi lấy danh sách ngành:", error);
    res.status(500).json({ message: "Lỗi server khi lấy danh sách ngành." });
  }
});

module.exports = router;
