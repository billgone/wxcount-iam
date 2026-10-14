  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, StrictBool, StrictStr
from typing import Any, ClassVar, Dict, List, Optional
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class TeamTreeNodeResponse(BaseModel):
     # noqa: E501
    children: Optional[List[TeamTreeNodeResponse]] = None
    code: Optional[StrictStr] = None
    id: Optional[StrictStr] = None
    is_builtin: Optional[StrictBool] = Field(default=None, alias="isBuiltin")
    name: Optional[StrictStr] = None
    parent_id: Optional[StrictStr] = Field(default=None, alias="parentId")
    path: Optional[StrictStr] = None
    __properties: ClassVar[List[str]] = ["children", "code", "id", "isBuiltin", "name", "parentId", "path"]

    model_config = ConfigDict(
        validate_by_name=True,
        validate_by_alias=True,
        validate_assignment=True,
        protected_namespaces=(),
    )

    def to_str(self) -> str:

        return pprint.pformat(self.model_dump(by_alias=True))

    def to_json(self) -> str:

        return json.dumps(to_jsonable_python(self.to_dict()))

    @classmethod
    def from_json(cls, json_str: str) -> Optional[Self]:

        return cls.from_dict(json.loads(json_str))

    def to_dict(self) -> Dict[str, Any]:

        excluded_fields: Set[str] = set([
        ])

        _dict = self.model_dump(
            by_alias=True,
            exclude=excluded_fields,
            exclude_none=True,
        )

        _items = []
        if self.children:
            for _item_children in self.children:
                if _item_children:
                    _items.append(_item_children.to_dict())
            _dict['children'] = _items
        return _dict

    @classmethod
    def from_dict(cls, obj: Optional[Dict[str, Any]]) -> Optional[Self]:

        if obj is None:
            return None

        if not isinstance(obj, dict):
            return cls.model_validate(obj)

        _obj = cls.model_validate({
            "children": [TeamTreeNodeResponse.from_dict(_item) for _item in obj["children"]] if obj.get("children") is not None else None,
            "code": obj.get("code"),
            "id": obj.get("id"),
            "isBuiltin": obj.get("isBuiltin"),
            "name": obj.get("name"),
            "parentId": obj.get("parentId"),
            "path": obj.get("path")
        })
        return _obj

TeamTreeNodeResponse.model_rebuild(raise_errors=False)
